# Курсовой проект

Веб-приложение для бронирования мест в коворкинге

Проект написан на Java 21 + Go.

Для работы требуется БД PostgreSQL. 

# Запуск приложения

1) Запустить команду для сборки Backend части:

    cd backend/booking

    ./gradlew build

    cd ../..
2) Запустить докер композ:

   docker-compose build 

   docker-compose up