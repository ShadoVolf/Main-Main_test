# Интеграция портала НПК-2 в проект NetBeans (WAR) для Apache Tomcat 8.5.79

## Совместимость с Apache Tomcat 8.5.79
- **Servlet / JSP API**: Tomcat 8.5.79 использует `javax.servlet.*` (Servlet 3.1 / JSP 2.3). Оригинальный `web.xml` (`version="3.0"`) и все 188 сервлетов полностью совместимы.
- **Java**: `javac.target=1.7` в `nbproject/project.properties`. Новые классы `servlets.api.JsonUtil` и `servlets.api.PortalApiServlet` написаны на чистой Java 7 без сторонних JAR-библиотек.
- **`META-INF/context.xml`**: Для Tomcat 8.5.79 атрибут `antiJARLocking` заменён на `antiResourceLocking="true"`, контекст `/Main`.
- **Браузерная совместимость**: Vite-сборка ориентирована на `es2018` с относительными путями (`./assets/...`), что корректно работает при деплое как `/Main` (WAR `Main.war`).

## Как использовать объединённый архив `Main-NetBeans-Unified.zip`
1. Скачайте и распакуйте `Main-NetBeans-Unified.zip`.
2. Откройте папку проекта в **NetBeans IDE** (`File -> Open Project`).
3. Проверьте в `Properties -> Libraries`, что подключены стандартные JAR-библиотеки из вашей IDE (`MySQLDriver`, `MSSQL4`, `ApacheCodec1.6`, `UCanAccess4`, `ApacheFileUpload`, `CommonS2.4`, `Mail1.6`, `Taglib`, `MariaDB1.8`, `ASCII1.8`) и сервер **Apache Tomcat 8.5.79**. Все внешние проекты-апплеты (`JavaMarker`, `JavaMeasureApplet`, `JavaNomenklatura`, `JavaOld`, `JavaSearch`, `JavaSpecification`) и внешняя зависимость `MyDBF.jar` удалены (чтение/запись DBF встроены в `Utils.dbf.*`).
4. Нажмите **Clean and Build (Очистить и собрать)** — NetBeans соберёт `dist/Main.war`, включающий и новый веб-интерфейс (`index.html`, `assets/*`), и все старые сервлеты, и новый REST-мост `/api/*`.
5. Загрузите `dist/Main.war` в Tomcat Manager или в `$CATALINA_HOME/webapps/Main.war`.
6. Откройте портал по адресу `http://<сервер>:8080/Main/`.
