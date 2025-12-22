# Photo Shop Project README

## Project Introduction

Photo Shop is an open-source photo sharing and trading system based on Java, including administrator backend and user frontend modules. The project uses the Spring Boot framework, combined with MyBatis, Redis, and MySQL, supporting functions such as publishing photos, comments, likes, favorites, posting requests, and transaction orders.

The project is divided into three main modules:

- `photo-admin`: Administrator backend interface module  
- `photo-web`: User frontend interface module  
- `photo-common`: Public components, entity classes, utility classes, and shared module  

## Features

- **User System**: Registration, login, SMS verification code, auto-login, user information management  
- **Content Publishing**: Publish photos, post requests, upload images, edit and delete content  
- **Interactive Features**: Commenting, liking, collecting, user behavior tracking  
- **Transaction System**: Request ordering, order management  
- **Backend Management**: Configuration management, category management, formula parameter management  
- **Data Pagination**: Supports paginated queries and conditional filtering  
- **Redis Cache**: Used for user sessions, verification codes, Token management  
- **Utility Support**: Date handling, JSON conversion, file upload, MD5 encryption, etc.  

## Technology Stack

- Spring Boot  
- MyBatis  
- Redis  
- MySQL  
- Maven  
- JDK 1.8+  
- RESTful API design  

## Module Descriptions

### photo-admin

Administrator backend interface module, providing backend functions such as system configuration, category management, and parameter configuration.

### photo-web

User frontend interface module, providing functions such as user registration and login, photo publishing, commenting, liking, posting requests, and transactions.

### photo-common

Shared module containing entity classes, utility classes, exception handling, pagination encapsulation, Redis tools, database Mapper interfaces, and more.

## Installation and Deployment

### Environment Requirements

- JDK 1.8+  
- Maven 3.5+  
- MySQL 5.7+  
- Redis 3.0+  

### Database Configuration

Configure database connection information in `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/photo_shop?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
```

### Redis Configuration

Configure Redis in `application.yml`:

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    lettuce:
      pool:
        max-active: 8
        max-wait: 2000
        max-idle: 4
        min-idle: 1
        timeout: 3000
```

### Starting the Project

Start the `photo-admin` and `photo-web` modules separately:

```bash
# Start admin module
cd photo-admin
mvn spring-boot:run

# Start web module
cd photo-web
mvn spring-boot:run
```

## Usage Instructions

### User Registration and Login

- `/account/register`: Register a new user  
- `/account/login`: User login  
- `/account/autoLogin`: Auto-login (based on Token)  
- `/account/logout`: Logout  

### Content Publishing

- `/postInfo/add`: Publish a photo  
- `/wanted/add`: Post a request  
- `/postInfo/updatePostInfoByPostId`: Edit photo content  
- `/wanted/updateWantedInfoByWantedId`: Edit request content  

### Interactive Features

- `/comment/postComment`: Post a comment  
- `/userAction/doAction`: User actions such as like, favorite, report  

### Backend Management

- `/baseConfig/loadDataList`: Configuration management  
- `/categoryInfo/loadDataList`: Category management  
- `/formulaParams/loadDataList`: Formula parameter management  

## Contribution Guide

Contributions of code and documentation improvements are welcome. Please follow these steps:

1. Fork the project  
2. Create a new branch (`git checkout -b feature/new-feature`)  
3. Commit your changes (`git commit -am 'Add some feature'`)  
4. Push the branch (`git push origin feature/new-feature`)  
5. Create a Pull Request  

## License

This project uses the MIT License. Please refer to the [LICENSE](LICENSE) file for details.