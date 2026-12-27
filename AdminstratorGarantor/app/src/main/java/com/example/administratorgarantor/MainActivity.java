package com.example.administratorgarantor;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private static final String[] CONFIRMATIONS = {
            "Este app só solicitará o recurso de administrador para si mesmo. Ele não pode conceder permissões a outros aplicativos.",
            "O recurso solicitado permite bloquear a tela deste aparelho. Ele não permite ler seus dados nem alterar permissões de outros apps.",
            "A ativação é opcional. O Android mostrará a tela oficial do sistema, onde você pode aceitar ou cancelar.",
            "Confirme que entendeu: Adminstrator Garantor poderá bloquear a tela enquanto estiver ativado como administrador."
    };

    private DevicePolicyManager devicePolicyManager;
    private ComponentName adminComponent;
    private TextView statusView;
    private Button lockButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        devicePolicyManager = getSystemService(DevicePolicyManager.class);
        adminComponent = new ComponentName(this, GarantorAdminReceiver.class);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_VERTICAL);
        int padding = (int) (24 * getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding, padding, padding);

        TextView title = new TextView(this);
        title.setText("Adminstrator Garantor");
        title.setTextSize(26);
        content.addView(title, matchWrap());

        TextView explanation = new TextView(this);
        explanation.setText(
                "Solicite o recurso de administrador do Android somente para este app. " +
                "Ele serve para bloquear a tela e não concede permissões a outros aplicativos."
        );
        explanation.setTextSize(16);
        explanation.setPadding(0, padding / 2, 0, padding / 2);
        content.addView(explanation, matchWrap());

        statusView = new TextView(this);
        statusView.setTextSize(14);
        content.addView(statusView, matchWrap());

        Button enableButton = new Button(this);
        enableButton.setText("Solicitar permissão");
        enableButton.setOnClickListener(view -> showConfirmation(0));
        content.addView(enableButton, matchWrap());

        lockButton = new Button(this);
        lockButton.setText("Bloquear tela agora");
        lockButton.setEnabled(false);
        lockButton.setOnClickListener(view -> confirmLockScreen());
        content.addView(lockButton, matchWrap());

        setContentView(content);
        updateStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (statusView != null) {
            updateStatus();
        }
    }

    private void showConfirmation(int index) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmação " + (index + 1) + " de 4")
                .setMessage(CONFIRMATIONS[index])
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .setPositiveButton(index == CONFIRMATIONS.length - 1 ? "Entendi" : "Continuar",
                        (dialog, which) -> {
                            if (index + 1 == CONFIRMATIONS.length) {
                                requestSystemAdminApproval();
                            } else {
                                showConfirmation(index + 1);
                            }
                        })
                .show();
    }

    private void requestSystemAdminApproval() {
        if (devicePolicyManager.isAdminActive(adminComponent)) {
            Toast.makeText(this, "O administrador já está ativado.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent request = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
        request.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent);
        request.putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                getString(R.string.admin_description)
        );
        startActivity(request);
    }

    private void updateStatus() {
        boolean active = devicePolicyManager.isAdminActive(adminComponent);
        statusView.setText(active
                ? "Status: administrador ativado. Você pode revogá-lo nas configurações de segurança do Android."
                : "Status: não ativado.");
        lockButton.setEnabled(active);
    }

    private void confirmLockScreen() {
        new AlertDialog.Builder(this)
                .setTitle("Bloquear a tela agora?")
                .setMessage("O aparelho será bloqueado imediatamente.")
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .setPositiveButton("Bloquear", (dialog, which) -> {
                    if (!devicePolicyManager.isAdminActive(adminComponent)) {
                        updateStatus();
                        Toast.makeText(this, "O administrador não está mais ativado.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    devicePolicyManager.lockNow();
                })
                .show();
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
    }
}
