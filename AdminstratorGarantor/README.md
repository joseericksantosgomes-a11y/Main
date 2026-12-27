# Adminstrator Garantor

Projeto Android mínimo em Java. O app solicita, com quatro confirmações próprias, o papel de administrador de dispositivo para si mesmo e depois abre a tela oficial de aprovação do Android.

O único recurso declarado é `force-lock`, que pode bloquear a tela do aparelho. O app não concede permissões a outros aplicativos nem contorna as proteções do Android. A aprovação pode ser cancelada pelo usuário e o papel pode ser revogado nas configurações de segurança do sistema.

APK para teste: [baixar a versão mais recente](https://github.com/joseericksantosgomes-a11y/Main/releases/latest/download/Adminstrator-Garantor-debug.apk). É uma compilação de depuração assinada com chave debug.

Abra a pasta no Android Studio para sincronizar e compilar o projeto. Requer Android SDK 35 e JDK compatível com Android Gradle Plugin 8.9.2.
