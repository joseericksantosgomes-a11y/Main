# Sensitivity Changer

Aplicativo Android nativo com tema escuro, campo para salvar o valor de sensibilidade e painel flutuante.

## Funcionalidades

- Solicita a permissão Android para exibir sobre outros apps.
- Salva o valor digitado localmente no dispositivo, sem limite de tamanho definido pelo app.
- Inclui uma prévia interativa na tela principal: arraste para testar a resposta do movimento com base no valor informado (100 equivale a 1×; a escala da prévia é limitada para manter o teste utilizável).
- Ao iniciar, fecha a tela principal e exibe um botão flutuante. Toque nele para abrir o painel; use **Minimizar** para recolher o painel ou **Fechar painel** para removê-lo.
- Mantém uma notificação enquanto o painel flutuante estiver em execução.

**Limitação importante:** o Android não fornece a um aplicativo comum uma API para alterar a sensibilidade da câmera, dos controles ou de jogos de outros aplicativos. O valor é aplicado à prévia interativa deste app; o botão **Ativar ajuste** alterna o estado visual do painel e não muda a sensibilidade em outros apps. Para alterar controles de um jogo, use as configurações oferecidas pelo próprio jogo.

## Requisitos e compilação

- Android 6.0 (API 23) ou superior.
- Android Studio com Android SDK Platform 35 e JDK 17.

Na raiz do repositório, execute:

```bash
./gradlew assembleDebug
```

O APK de depuração ficará em `app/build/outputs/apk/debug/app-debug.apk`. Instale com:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

O APK de depuração é para teste e instalação direta; não é uma versão assinada para publicação na Play Store.
