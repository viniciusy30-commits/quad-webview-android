# Quad WebView

Aplicativo Android nativo em Kotlin que exibe quatro WebViews simultâneos em uma grade 2x2.

## Isolamento das sessões

O AndroidX WebKit possui a API `MULTI_PROFILE`, usada por `MainActivity` para
criar os perfis persistentes `quadrant-1` a `quadrant-4`. Cada perfil mantém
cookies, `localStorage`, cache e demais dados de navegação separados.

`WebView.setDataDirectorySuffix()` não é usado para esses quatro WebViews porque
ele é definido uma única vez por processo. Portanto, não é possível atribuir
quatro sufixos diferentes dentro da mesma Activity. Declarar cada WebView em
`android:process` também não funcionaria: uma View não pode ser anexada à
hierarquia de outra Activity/processo. Para este layout 2x2, a API de perfis
do AndroidX é a implementação correta.

Em dispositivos cujo Android System WebView não oferece `MULTI_PROFILE`, o app
exibe uma mensagem solicitando a atualização do componente, em vez de abrir
quatro WebViews com uma sessão compartilhada.

## Abrir no Android Studio

Abra a pasta `android-app` como um projeto Gradle. O projeto usa:

- Kotlin 2.0.21
- Android Gradle Plugin 8.7.3
- `androidx.webkit:webkit:1.13.0`
- `androidx.constraintlayout:constraintlayout:2.2.0`

A permissão `INTERNET` já está declarada no Manifest. O projeto trava a tela
em retrato para manter os quatro quadrantes utilizáveis em celulares comuns.