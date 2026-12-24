# Sensitivity Changer

Aplicativo Android nativo em Kotlin, com interface escura, valor de sensibilidade salvo no dispositivo e painel flutuante. O app inclui uma prévia interativa dentro dele: arraste a área de teste e veja como o valor altera a resposta do movimento.

## Compilar

Requer Android Studio com Android SDK Platform 35 e JDK 17.

```bash
./gradlew assembleDebug
```

O APK de depuração será gerado em `app/build/outputs/apk/debug/app-debug.apk`. Para instalar com ADB:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Abra o app, conceda a permissão de sobreposição nas configurações do Android e toque em **Ativar painel flutuante**. O botão **Minimizar** recolhe o painel para a bolha; **Fechar painel** remove a sobreposição.

## Limite do Android

Um app Android comum não pode alterar a sensibilidade da câmera ou os controles de outros apps/jogos. O valor funciona na prévia interativa incluída neste app, e o painel flutuante mantém um estado visual; nenhum dos dois controla aplicativos externos.

Para detalhes, consulte [`app/README.md`](app/README.md).
