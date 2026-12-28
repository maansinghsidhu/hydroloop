# HydroLoop — Divisor de circuitos de piso radiante e balanceador de coletores

**HydroLoop** (`com.northfield.hydroloop`) é uma ferramenta de engenharia comercial para Android que funciona 100% offline, projetada para técnicos de HVAC hidrônico, instaladores de piso radiante e estimadores mecânicos.

## Principais recursos
- **Tela interativa de tubos PEX em serpentina**: Controles ao vivo de espaçamento de `6"`, `9"` e `12"` com circuitos divididos por cores automaticamente limitados a `250–300 ft` para PEX com barreira de O2 de `1/2"` e `5/8"`.
- **Motor hidrônico de lajes e glicol**: Calcula a capacidade do piso em BTU/hr·ft² em construções sobre laje, argamassa leve e vigotas, valores R de revestimentos, GPM necessário (`BTU / (500 × ΔT × fatorGlycol)`), perda de carga Hazen-Williams e voltas das válvulas de balanceamento do coletor.
- **Mostradores de balanceamento com fluxômetro no coletor**: Painel visual de marcação de balanceamento porta a porta com metas de calibração de um quarto de volta.
- **Widget de tela inicial Glance**: Tabela de balanceamento da casa de caldeiras ao vivo (`Porta Nº → GPM alvo → Voltas da válvula`) diretamente na tela inicial do Android.
- **Exportação instantânea de lista de corte**: CSV offline (protegido contra injeção de fórmulas), compartilhamento de lista de corte em texto simples e exportação Pro em PDF com marca de cronogramas de bombas e circuitos.
- **HydroLoop Pro**: Biblioteca de trabalhos multi-edifício, predefinições de misturas de glicol, matriz de comparação de custos de espaçamento, analisador de fotos de coletores/plantas do Firebase AI Logic (`gemini-2.5-flash`) e backup opcional no Firestore + Firebase Auth vinculado ao inquilino.

## Garantia de privacidade
| Categoria de dados | Modo gratuito offline | Sincronização cloud e IA Pro opcionais |
|---|---|---|
| Projetos de zonas e coletores | Armazenados localmente no Room + DataStore | Firestore criptografado e vinculado ao usuário (`hydroloop`) ao fazer login |
| Anúncios e rastreadores | Sem anúncios, sem SDK de publicidade de terceiros | Sem anúncios, sem SDK de publicidade de terceiros |
| Permissões | Zero permissões sensíveis em tempo de execução | Seletor de fotos do Android (sem necessidade de permissão de armazenamento) |

## Compilar a partir do código-fonte
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
