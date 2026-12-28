# Política de privacidade — HydroLoop (`com.northfield.hydroloop`)

**Data de vigência:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)

## 1. Arquitetura focada em funcionamento offline
O HydroLoop opera 100% offline por padrão. Todos os cálculos de piso radiante, projetos de circuitos PEX, zonas de coletores e cronogramas de balanceamento são armazenados localmente no seu dispositivo usando Android Room e Preferences DataStore. O HydroLoop solicita **zero permissões sensíveis em tempo de execução** (sem localização, contatos, microfone ou acesso amplo ao armazenamento).

## 2. Sincronização em nuvem e autenticação opcionais (Pro)
Se você optar por fazer login com Google opcionalmente nas Configurações para habilitar o backup entre dispositivos:
- A autenticação é gerenciada por meio do Google Credential Manager e Firebase Authentication (inquilino do Identity Platform `hydroloop-kpk3z`).
- Os backups de seus trabalhos hidrônicos e preferências são armazenados estritamente sob o seu caminho de usuário privado no Cloud Firestore (banco de dados `hydroloop`) e nunca são compartilhados com terceiros ou usados para fins publicitários.
- Você pode sair da conta ou excluir seus dados sincronizados a qualquer momento nas Configurações.

## 3. Assistente opcional de IA de foto para balanceamento (Pro)
Quando você seleciona explicitamente a foto de um coletor ou planta usando o seletor de fotos do Android para extração de zonas por IA, a imagem selecionada e o contexto do prompt são transmitidos via TLS ao Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para gerar suas recomendações de zonas radiantes.

## 4. Assinaturas e pagamentos
As assinaturas no aplicativo e os desbloqueios vitalícios são processados com segurança pelo Google Play Billing. A Northfield Software LTD não coleta nem armazena informações de cartão de crédito ou conta bancária.

## 5. Contato
Dúvidas ou solicitações de exclusão de dados: **support@northfieldsoftware.co.uk**
