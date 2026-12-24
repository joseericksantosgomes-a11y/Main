# Sensitivity Changer

Aplicativo Android nativo com tema escuro, perfil local de sensibilidade e painel flutuante. Este projeto fica na branch `sensitivity-changer-app`.

## Baixar o aplicativo

**[Baixar o APK mais recente](https://github.com/joseericksantosgomes-a11y/Main/releases/latest/download/SensitivityChanger.apk)**

Depois de baixar, abra o arquivo APK no Android e confirme a instalação. O Android poderá solicitar que você permita a instalação de apps dessa origem. Na primeira utilização, conceda a permissão de sobreposição para mostrar a bolha flutuante.

Se ainda não houver uma versão publicada, consulte [Releases](https://github.com/joseericksantosgomes-a11y/Main/releases) ou a execução mais recente em [Actions](https://github.com/joseericksantosgomes-a11y/Main/actions/workflows/android-release.yml).

## Recursos

- Interface profissional em tema escuro.
- Campo para salvar um valor de sensibilidade sem limite máximo.
- Permissão e botão para iniciar a interface flutuante.
- Bolha arrastável e painel com opções para ativar/desativar o perfil local, minimizar ou encerrar.
- APK de teste publicado automaticamente ao enviar uma tag `sensitivity-changer-v*`.

## Limite do Android

O perfil é armazenado localmente. Android não oferece a aplicativos comuns uma API para modificar a sensibilidade da câmera ou os controles internos de outros aplicativos. O painel não injeta entradas nem altera apps de terceiros.

## Compilar

Abra esta branch no Android Studio com JDK 17 e Android SDK 35, ou execute `gradle :app:assembleDebug` com Gradle 8.9. O APK de teste é gerado em `app/build/outputs/apk/debug/app-debug.apk`.
