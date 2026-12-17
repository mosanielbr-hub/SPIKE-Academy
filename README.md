# SPIKE Academy

Aplicativo Android experimental e open source para ensinar programação em blocos no LEGO SPIKE Prime por meio de lições curtas, explicações técnicas, exercícios e gamificação.

> Este é um projeto independente, educacional e comunitário. Não é afiliado, patrocinado ou aprovado pela LEGO.

## Objetivo

Ensinar os fundamentos e as práticas de programação do SPIKE Prime. O aplicativo não substitui o SPIKE App e, nesta proposta, não conecta nem envia programas ao Hub. O estudante poderá testar os conceitos no ambiente oficial e no robô físico.

## Tecnologias

- Kotlin
- Jetpack Compose
- Android Gradle Plugin
- Gradle
- GitHub Actions para compilação automatizada do APK

## Requisitos

- JDK 17
- Android SDK 37
- Gradle 9.6.0
- Android Studio compatível com Android Gradle Plugin 9.5

## Compilação

Com Gradle 9.6.0 instalado e Android SDK configurado:

```bash
gradle assembleDebug
```

O APK de depuração será gerado em:

```
app/build/outputs/apk/debug/app-debug.apk
```

Também é possível compilar automaticamente pelo GitHub Actions. Acesse a aba **Actions**, abra a execução mais recente de **Android APK Build** e baixe o artefato `spike-academy-debug-apk`.

## Estado do projeto

**v0.1.0 — Fundação e protótipo navegável**

- Estrutura Android inicial.
- Interface inicial em Jetpack Compose com navegação entre Aprender, Praticar, Biblioteca, Conquistas e Perfil.
- Trilha inicial de seis unidades didáticas.
- Identidade visual escura com roxo e componentes reutilizáveis.
- Identidade visual inicial em preto e roxo.
- Workflow de compilação automática do APK.

O conteúdo didático, as trilhas, os exercícios e o sistema de progresso serão desenvolvidos nas próximas etapas.

## Licença

Distribuído sob a licença MIT. Consulte o arquivo [LICENSE](LICENSE).

## Aviso de marca

LEGO, LEGO Education e SPIKE Prime são marcas de seus respectivos proprietários. Os nomes são utilizados apenas para identificar a plataforma educacional abordada pelo projeto. A identidade visual, os textos e os recursos gráficos do SPIKE Academy serão desenvolvidos de forma independente.
