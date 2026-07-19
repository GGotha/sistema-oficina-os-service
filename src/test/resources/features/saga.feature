# language: pt
Funcionalidade: Saga orquestrado da ordem de serviço

  O OS Service coordena o fluxo distribuído da ordem de serviço, avançando
  entre orçamento, execução e pagamento, e compensando em caso de falha.

  Cenário: Fluxo completo com pagamento aprovado
    Dado uma nova ordem de serviço com dois itens
    Quando a saga é iniciada
    E o billing informa que o orçamento foi gerado
    E o cliente aprova o orçamento
    E a execução é finalizada
    E o pagamento é confirmado
    Então a saga deve estar com status "CONCLUIDO"
    E a ordem de serviço deve estar com status "PAGA"

  Cenário: Compensação por falha na execução
    Dado uma nova ordem de serviço com dois itens
    Quando a saga é iniciada
    E o billing informa que o orçamento foi gerado
    E o cliente aprova o orçamento
    E a execução falha por "peça indisponível"
    Então a saga deve estar com status "COMPENSADO"
    E a ordem de serviço deve estar com status "CANCELADA"
    E o comando de liberar peças deve ter sido enviado
    E o comando de cancelar orçamento deve ter sido enviado
