# SPIKE Academy

<p align="center"><img src="docs/assets/spike-academy-logo.webp" alt="SPIKE Academy" width="300"></p>

**Aprenda programação. Desenvolva a lógica. Leve o conhecimento para o robô.**

O **SPIKE Academy** é um aplicativo Android independente e de código aberto, criado para apoiar o aprendizado de programação aplicada ao **LEGO SPIKE Prime**. A proposta é organizar o conteúdo em unidades didáticas, explicações objetivas, exemplos e exercícios progressivos, tornando o estudo mais acessível e estruturado.

> Projeto independente, educacional e comunitário. Não é afiliado, patrocinado ou endossado pela LEGO.

---

## Visão geral

O SPIKE Academy está sendo desenvolvido como uma plataforma complementar de aprendizagem. Seu foco é ensinar os conceitos de programação utilizados no SPIKE Prime e ajudar o estudante a compreender como a lógica se transforma em comportamentos de um robô.

O aplicativo **não pretende substituir o SPIKE App**. Nesta fase, ele não programa nem se conecta diretamente ao Hub. O estudante aprende no SPIKE Academy e pode aplicar os conceitos posteriormente no ambiente oficial e no robô físico.

## Objetivos

- Ensinar fundamentos de lógica e programação de forma progressiva.
- Explicar os recursos de programação e os componentes do SPIKE Prime.
- Apresentar exemplos relacionados a situações reais de robótica.
- Propor exercícios para reforçar a compreensão.
- Organizar a evolução do estudante por unidades e atividades.

## Conteúdo planejado

A trilha inicial está organizada em seis unidades:

| Unidade | Tema | Conteúdo |
| --- | --- | --- |
| 01 | Primeiros passos | Lógica, sequência de comandos e programação em blocos. |
| 02 | Motores e movimento | Portas, potência, direção e duração dos movimentos. |
| 03 | Sensores | Leitura de dados e interação com o ambiente. |
| 04 | Estruturas de controle | Condições, comparações e repetições. |
| 05 | Dados e organização | Variáveis, operadores e funções. |
| 06 | Desafios de robótica | Aplicação dos conceitos em desafios práticos. |

O conteúdo será implementado gradualmente. A lista representa a estrutura planejada, não significa que todas as lições já estejam disponíveis.

## Aplicativo

Atualmente, o aplicativo possui quatro áreas principais:

- **Aprender:** trilha de unidades e acesso às lições.
- **Praticar:** espaço reservado para exercícios.
- **Biblioteca:** área para materiais de consulta.
- **Configurações:** nome do estudante e preferência de tema.

### Identidade visual

A logo do SPIKE Academy está em `docs/assets/spike-academy-logo.webp`. O ícone do aplicativo Android usa um drawable vetorial nativo em `app/src/main/res/drawable/spike_academy_icon.xml`.

### Capturas de tela

As capturas serão adicionadas conforme as interfaces forem validadas.

<!--
Quando houver imagens, organizar nesta seção:
![Tela inicial](docs/images/home.png)
![Trilha de aprendizagem](docs/images/learning-path.png)
-->

## Tecnologias

- **Kotlin** — linguagem principal.
- **Jetpack Compose** — construção da interface Android.
- **Material 3** — componentes e sistema visual.
- **Gradle** — automação de build.
- **GitHub Actions** — compilação automatizada do APK.

## Ambiente de desenvolvimento

Requisitos atuais do projeto:

- JDK 17.
- Android SDK com a plataforma de compilação exigida pelo projeto (API 37.1).
- Gradle 9.6.0.
- Android Gradle Plugin 9.5.0.
- Android Studio compatível com essa configuração.

## Como compilar

Com o ambiente Android configurado, execute na raiz do repositório:

```bash
gradle assembleDebug
```

O APK de depuração será gerado em:

```
app/build/outputs/apk/debug/app-debug.apk
```

### Compilação pelo GitHub Actions

O repositório também possui um workflow de compilação automatizada:

1. Acesse a aba **Actions**.
2. Abra a execução do workflow **Android APK Build**.
3. Quando a execução terminar com sucesso, baixe o artefato `spike-academy-debug-apk`.

## Estado atual

**Versão de desenvolvimento: 0.1.0 — Fundação e protótipo navegável**

Implementado até o momento:

- Estrutura inicial do projeto Android.
- Tema escuro com identidade visual em preto e roxo.
- Navegação entre as cinco áreas principais.
- Estrutura inicial da trilha com seis unidades.
- Componentes de interface reutilizáveis.
- Workflow de compilação Android no GitHub Actions.

Em desenvolvimento:

- Conteúdo completo da Unidade 01 — Primeiros passos.
- Lições com explicações e exemplos.
- Exercícios com correção e feedback.
- Evolução do acompanhamento de progresso.

## Diretrizes do projeto

- Manter o aplicativo simples, organizado e focado no aprendizado.
- Desenvolver e validar cada etapa antes de ampliar o escopo.
- Priorizar conteúdo didático correto e exemplos aplicáveis ao SPIKE Prime.
- Não implementar recursos de conexão ou programação do Hub sem uma decisão explícita de escopo.

## Contribuição

Sugestões, correções e contribuições são bem-vindas. Consulte [CONTRIBUTING.md](CONTRIBUTING.md) antes de propor alterações.

## Licença

Este projeto é distribuído sob a licença [MIT](LICENSE).

## Marcas registradas

LEGO, LEGO Education e SPIKE Prime são marcas de seus respectivos proprietários. Esses nomes são utilizados apenas para identificar a plataforma educacional abordada. O SPIKE Academy é um projeto independente e não possui vínculo oficial com a LEGO.
