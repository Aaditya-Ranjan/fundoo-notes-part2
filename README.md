# Fundoo Notes - Backend Part 2

Advanced backend development building on Part 1 foundations.

## Part 2 Covers
- Redis Token Caching (OTP, blacklist, token metadata)
- Note-level Caching (@Cacheable, @CachePut, @CacheEvict)
- JMS Async Email Events (ActiveMQ + @JmsListener)
- RabbitMQ Reminder Events (Exchange + Queue + @RabbitListener)
- AOP Logging Aspect (@Before, @After, @AfterThrowing)
- AOP Performance Monitoring (@Around + execution time)
- Spring Batch Excel Import (ItemReader, ItemProcessor, ItemWriter)
- Spring Cloud Gateway + Service Discovery concept

## Tech Stack (Part 2 additions)
- Redis + Spring Cache
- ActiveMQ (JMS)
- RabbitMQ (Spring AMQP)
- Spring Batch + Apache POI
- Spring AOP
- Spring Cloud Gateway

## Database
- MySQL: fundoo_notes | Redis: localhost:6379
- RabbitMQ: localhost:5672 | ActiveMQ: localhost:61616
