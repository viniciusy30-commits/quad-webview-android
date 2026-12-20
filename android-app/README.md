# Quad WebView

Aplicativo Android nativo em Kotlin com seis WebViews simultâneos, organizados em duas colunas e três fileiras. As quatro primeiras mantêm a grade 2x2 original; deslize a tela para cima para chegar às instâncias 5 e 6.

## Isolamento das sessões

O AndroidX WebKit usa a API `MULTI_PROFILE` para criar seis perfis persistentes: `quadrant-1` a `quadrant-6`. Cada perfil mantém cookies, `localStorage`, cache e demais dados de navegação separados. Os nomes e dados dos perfis 1 a 4 foram mantidos, e os perfis 5 e 6 são novos.

`WebView.setDataDirectorySuffix()` não é usado, pois ele é definido uma única vez por processo e não permite atribuir seis sufixos diferentes a WebViews dentro da mesma Activity. Declarar cada WebView em `android:process` também não resolveria o layout: uma View não pode ser anexada à hierarquia de outra Activity/processo.

Em dispositivos cujo Android System WebView não oferece `MULTI_PROFILE`, o app mostra uma mensagem solicitando a atualização do componente, em vez de abrir sessões compartilhadas. Nas páginas web, a rolagem vertical continua na própria página enquanto ela puder rolar; ao chegar ao limite da página, o gesto pode mover a tela para outra fileira.

## Abrir no Android Studio

Abra a pasta `android-app` como um projeto Gradle. O projeto usa:

- Kotlin 2.0.21
- Android Gradle Plugin 8.7.3
- `androidx.webkit:webkit:1.13.0`
- `androidx.constraintlayout:constraintlayout:2.2.0`

A permissão `INTERNET` já está declarada no Manifest. O projeto trava a tela em retrato para manter os painéis utilizáveis em celulares comuns.
