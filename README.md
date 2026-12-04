# AMETHYST Android

Motor Android nativo do projeto AMETHYST, desenvolvido em Kotlin.

## O que foi criado

- Projeto Android com Gradle Kotlin DSL.
- Tela inicial nativa para teste.
- Seletor de documentos do Android para escolher arquivos de áudio locais.
- Comandos básicos de reprodução, pausa e parada com AndroidX Media3 ExoPlayer.
- Contrato `PlaybackEngine`, que separa a interface do mecanismo de áudio.
- Adaptador `Media3PlaybackEngine`.

## Estrutura

```text
.
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/amethyst/player/
│           ├── MainActivity.kt
│           └── audio/
│               ├── PlaybackEngine.kt
│               └── Media3PlaybackEngine.kt
└── README.md
```

## Arquitetura planejada

```text
Interface AMETHYST (Base44)
          |
          v
Camada de integração nativa
          |
          v
PlaybackEngine
          |
          v
Media3PlaybackEngine
          |
          v
Android / saída de áudio
```

## Autenticação

Não há autenticação implementada. A reprodução de arquivos locais não exige conta, senha ou token. Caso funções online futuras exijam autenticação, ela deverá ficar isolada em módulo próprio. Credenciais não devem ser incluídas no código-fonte nem armazenadas em texto puro.

## Limites técnicos importantes

O uso do ExoPlayer não garante, por si só, reprodução bit-perfect, suporte a qualquer taxa de amostragem/profundidade de bits ou ausência de processamento do sistema. Esses recursos exigem implementação específica e testes em dispositivos e rotas de áudio reais.

## Próximas etapas

1. Validar a sincronização Gradle e compilar no Android Studio.
2. Testar seleção e reprodução de arquivos locais.
3. Implementar reprodução em segundo plano com serviço e controles de mídia.
4. Adicionar fila, metadados, estados e tratamento de erros.
5. Testar formatos e saída USB/Bluetooth em aparelhos reais.
6. Estabilizar a API nativa e então definir a ponte com Base44.
7. Implementar e validar requisitos avançados de áudio Hi-Fi, sem prometer bit-perfect antes dos testes.

## Ambiente inicial

- Android Gradle Plugin: 8.7.3
- Kotlin: 2.0.21
- Compile SDK: 35
- Minimum SDK: 26
- Java target: 17
- AndroidX Activity: 1.9.3
- AndroidX Media3 ExoPlayer: 1.5.1

Estas versões são uma base inicial e precisam ser validadas em conjunto no Android Studio.
