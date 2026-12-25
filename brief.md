Goal: 我想要创建两个module, 基于spring boot/cloud 体系，其中一个module 用来提供一个服务 order-svc，注册到consul。另一个module 在接收到客户请求后调用这个order-svc。支持负载均衡，使用 roundrobind 策略。并且，项目完成后，能使用docker 模拟在本机部署多个order-svc以测试负载均衡是否生效  
   
Done looks like: 客户在浏览器访问指定接口后，能完成 order-svc 的调用  
