<%-- 
    Document   : SuccessUpload
    Created on : 28.11.2012, 16:29:20
    Author     : User
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>File Upload Finish</title>
    </head>
    <body>
        <h1>Uploading file complete</h1>
         <jsp:useBean id="File" class="servlets.ProgramFile" scope="application"/>
         <h3>
   Название: <%= File.getName()%><br>
   Версия: <%= File.getVersion()%><br>
    <a href="SoftSelect?Razdel=1">Назад</a>
         </h3>
    </body>
</html>
