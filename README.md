<!--
  SPIKE Academy — README
  Capturas em docs/assets/screenshots/
-->

<p align="center">
  <img src="docs/assets/spike-academy-logo.webp" alt="SPIKE Academy" width="210">
</p>

<h1 align="center">SPIKE Academy</h1>

<p align="center">
  <strong>Aprenda a programar. Entenda a lógica. Construa robôs melhores.</strong>
</p>

<p align="center">
  <img alt="Plataforma" src="https://img.shields.io/badge/plataforma-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white">
  <img alt="Linguagem" src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white">
  <img alt="Interface" src="https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white">
  <img alt="Licença MIT" src="https://img.shields.io/badge/licença-MIT-16A085?style=for-the-badge">
</p>

<p align="center">
  <em>Uma plataforma independente para aprender programação aplicada ao LEGO® SPIKE™ Prime.</em>
</p>

---

## ✨ O que é o SPIKE Academy?

O **SPIKE Academy** é um aplicativo Android educacional que transforma conceitos de programação e robótica em uma trilha de aprendizagem guiada. O estudante avança por módulos, entende como os blocos funcionam, consulta uma biblioteca de referência e pratica reconstruindo programas inspirados em situações reais de robótica.

A proposta é ir além de decorar blocos: entender **o que cada comando faz, por que ele é usado e como os comandos trabalham juntos**.

> 🎓 Projeto independente e comunitário. O SPIKE Academy não é afiliado, patrocinado ou endossado pela LEGO.

---

## 📱 Conheça o aplicativo

As telas abaixo mostram diferentes partes da experiência: trilha de aprendizagem, lições, biblioteca de blocos e desafios de programação.

<p align="center">
  <img src="docs/assets/screenshots/home.webp" alt="Tela inicial e trilha de aprendizagem" width="30%">
  &nbsp;
  <img src="docs/assets/screenshots/lesson.webp" alt="Exemplo de lição com explicações e blocos" width="30%">
  &nbsp;
  <img src="docs/assets/screenshots/library.webp" alt="Biblioteca de blocos" width="30%">
</p>
<p align="center">
  <img src="docs/assets/screenshots/challenges.webp" alt="Lista de desafios de programação" width="30%">
  &nbsp;
  <img src="docs/assets/screenshots/module-06.webp" alt="Programação prática do módulo 6" width="30%">
  &nbsp;
  <img src="docs/assets/screenshots/challenge-detail.webp" alt="Detalhes de um desafio de programação" width="30%">
</p>

<sub>Capturas reais do aplicativo. No GitHub, as imagens podem ser abertas individualmente para visualização em tamanho completo.</sub>

---

## 🧭 Como funciona a trilha de aprendizagem?

A área **Aprender** organiza o conteúdo em seis módulos progressivos. Cada módulo introduz conceitos, apresenta blocos e exemplos e prepara o estudante para conteúdos mais avançados.

| Módulo | Tema | O que você aprende |
|:--:|---|---|
| 01 | **Primeiros passos** | Lógica, eventos, sequência de comandos e estrutura de um programa. |
| 02 | **Motores e movimento** | Portas, potência, velocidade, direção e duração dos movimentos. |
| 03 | **Sensores** | Leitura de dados e interação do robô com o ambiente. |
| 04 | **Estruturas de controle** | Condições, comparações, repetições e fluxo de execução. |
| 05 | **Dados e organização** | Variáveis, operadores e funções para organizar programas. |
| 06 | **Introdução à programação prática** | Seis programações de robótica explicadas passo a passo. |

### 🔬 Módulo 06 — Programação prática

O último módulo conecta os conceitos estudados com estratégias usadas em robôs reais. São seis exemplos:

1. Giro à direita.
2. Giro à esquerda.
3. Andar reto com giroscópio.
4. Contabilizar deslocamento em graus.
5. Alinhar pela cor.
6. Seguir linha com controle proporcional (KP).

As explicações apresentam o objetivo, o problema, a programação e a função dos blocos utilizados.

---

## 🧩 Desafios de programação

A área **Desafio** propõe atividades para reconstruir programas e testar a compreensão da lógica. São **13 desafios**, com objetivos, dicas, explicações dos blocos e perguntas de verificação.

Entre os temas abordados:

- Giros controlados pelo giroscópio.
- Medição e controle de deslocamento.
- Correção de trajetória.
- Alinhamento e leitura de cores.
- Seguidor de linha proporcional e PID.
- Busca de oponente com sensor ultrassônico.
- Controle de movimento por ângulo e por tempo.

A ideia é observar um programa, compreender sua estrutura e reconstruí-lo usando os blocos adequados.

---

## 📚 Biblioteca de blocos

A **Biblioteca** funciona como um guia de consulta. Os blocos são organizados por categoria, com exemplos visuais e explicações sobre suas funções.

Categorias disponíveis incluem:

- **Motores** — comandos e leituras dos motores.
- **Movimento** — deslocamento e direção da base.
- **Luz** — matriz de LEDs e indicadores do Hub.
- **Eventos** — início e disparo de scripts.
- **Controle** — esperas, condições e repetições.

A biblioteca ajuda a identificar um bloco antes de utilizá-lo em uma lição ou desafio.

---

## 🎨 Interface e experiência

- Interface Android nativa construída com **Jetpack Compose**.
- Identidade visual inspirada no universo de robótica educacional.
- Tema claro e tema escuro.
- Navegação por quatro áreas: **Aprender, Desafio, Biblioteca e Configurações**.
- Conteúdo visual com exemplos de blocos e programações.

---

## 🛠️ Tecnologias utilizadas

| Tecnologia | Aplicação |
|---|---|
| **Kotlin** | Linguagem principal do aplicativo. |
| **Jetpack Compose** | Interface Android declarativa. |
| **Material 3** | Componentes e elementos visuais. |
| **Scratch Blocks** | Editor de programação em blocos utilizado nas atividades interativas. |
| **Gradle** | Automação e gerenciamento da compilação. |
| **GitHub Actions** | Integração contínua e geração automatizada do APK. |

---

## 🚀 Baixar e executar

### Baixar o APK

O APK mais recente gerado para a versão publicada na branch `main` fica disponível nesta execução do GitHub Actions:

<p align="center">
  <a href="https://github.com/mosanielbr-hub/SPIKE-Academy/actions/runs/50589175583">
    <img alt="Baixar APK — Android APK Build #324" src="https://img.shields.io/badge/⬇%20Baixar%20APK-Android%20APK%20Build%20%23325-7F52FF?style=for-the-badge&logo=android&logoColor=white">
  </a>
</p>

1. Abra a execução pelo botão acima.
2. Aguarde o status **Success**.
3. Na seção **Artifacts**, baixe `spike-academy-debug-apk`.
4. Extraia o ZIP e instale o APK em um dispositivo Android.

> Os artefatos do GitHub Actions são temporários e podem expirar. Para versões futuras, consulte a execução mais recente com resultado **Success** na aba [Actions](https://github.com/mosanielbr-hub/SPIKE-Academy/actions).

### Compilar localmente

Requisitos configurados no projeto:

- JDK 17.
- Android SDK / plataforma de compilação API 37.
- Android Gradle Plugin e Gradle nas versões definidas pelos arquivos do projeto.
- Android Studio compatível com essa configuração.

Na raiz do repositório, execute:

```bash
./gradlew assembleDebug
```

No Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

O APK será gerado em:

```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 🗺️ Estrutura do projeto

```text
SPIKE-Academy/
├── .github/workflows/       # Build automatizado
├── app/
│   └── src/main/
│       ├── assets/          # Recursos do editor
│       ├── java/            # Código Kotlin e telas Compose
│       └── res/             # Recursos Android
├── docs/
│   └── assets/              # Logo e imagens da documentação
├── web-editor/              # Fontes do editor Scratch Blocks
├── CONTRIBUTING.md
├── LICENSE
└── README.md
```

---

## 🤝 Contribuir

Ideias, correções e melhorias são bem-vindas!

1. Faça um fork do repositório.
2. Crie uma branch para sua alteração.
3. Faça commits objetivos e documente mudanças relevantes.
4. Abra um Pull Request descrevendo o que foi alterado e como testar.

Consulte [CONTRIBUTING.md](CONTRIBUTING.md) antes de contribuir.

---

## 📄 Licença e marcas

Este projeto é distribuído sob a licença [MIT](LICENSE).

LEGO, LEGO Education e SPIKE Prime são marcas de seus respectivos proprietários. Os nomes são utilizados somente para identificar a plataforma educacional abordada. O SPIKE Academy é um projeto independente, sem vínculo oficial com a LEGO.

<p align="center">
  <strong>Feito para quem aprende construindo. 🤖</strong><br>
  <sub>SPIKE Academy — programação, lógica e robótica em uma só trilha.</sub>
</p>
