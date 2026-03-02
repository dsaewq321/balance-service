# balance-service

### API
there are the apis. more details see:[BalanceController](src/main/java/com/example/balanceservice/controller/BalanceController.java)
```
#发起交易
POST http://localhost:8080/api/v1/balances/transactions

#查询交易
GET http://localhost:8080/api/v1/balances/transactionsHistory/{{userId}}

#查询余额
GET http://localhost:8080/api/v1/balances/{{userId}}
```
