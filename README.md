Sistema de E-commerce - Microsserviços
Projeto da disciplina de Sistemas Distribuídos (UTFPR) implementando uma arquitetura de e-commerce com Java (Spring Boot), MongoDB e RabbitMQ.


Requisitos
Java 21

MongoDB rodando localmente na porta 27017 configurado como Replica Set (rs0)

RabbitMQ rodando localmente nas portas 5672 (AMQP) e 15672 (painel web)



Serviços e Portas
loja-web (8080): interface web e gravação de pedidos no MongoDB

cep-service (8081): consulta de CEP via REST

produtos-service (8082): catálogo de produtos via REST e controle de estoque via fila

gerenciador-eventos: lê inserções no MongoDB (Change Stream), envia para as filas do RabbitMQ e atualiza o status final dos pedidos

pagamento-service: valida o pagamento e envia valores negativos para a DLQ (fila.pagamento.dlq)

fiscal-service: emissão de nota fiscal

entrega-service: despacho para transportadora

email-service: envio das notificações no console





Como executar
Inicie os serviços do MongoDB (rs0) e do RabbitMQ.

Abra o PowerShell na pasta raiz do projeto e execute o script abaixo para iniciar todos os serviços em janelas separadas:

$servicos = @("gerenciador-eventos", "cep-service", "produtos-service", "pagamento-service", "fiscal-service", "entrega-service", "email-service", "loja-web")

foreach ($s in $servicos) {
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$host.UI.RawUI.WindowTitle = '$s'; Set-Location '.$s'; .\mvnw.cmd spring-boot:run"
Start-Sleep -Seconds 2
}

Acesse http://localhost:8080 no navegador.

Para encerrar todos os serviços Java pelo terminal:

taskkill /F /IM java.exe
