<%-- 
    Document   : registration
    Created on : 26.05.2012, 19:24:55
    Author     : DIma
--%>

<%@page contentType="text/html" pageEncoding="cp1251"%>

<!DOCTYPE html>

<html>
  <head>
        <meta http-equiv="Content-Type" content="text/html; charset=windows-1251" />
    <title>Форма регистрации</title>
  </head>
  <body>
  <h1>Регистрация посетителей</h1>
 
   <form action="AddUser" method="post">
       <a> Пользователь: </a> <br> <input type="text" name="user" size="15"><br>
      <a> Пароль:       </a> <br><input type="password" name="password" size="15"><br>
      Email:       <br> <input type="text" name="email" size="20"><br>
      Телефон:     <br><input type="text" name="phone" size="20" ><br>
      ФИО:     <br><input type="text" name="Fname" size="30" > <input type="text" name="Nname" size="30" > <input type="text" name="Pname" size="30" ><br>
      Комплекс:     <br><input type="text" name="complex" size="20" ><br>
      Отдел:     <br><input type="text" name="otdel" size="20" ><br>
      <p>
      <table>
          <tr>
          <th><small>
              <input type="submit" name="save" value="Сохранить">
          </small>
          <th><small>
              <input type="submit" name="cancel" value="Выйти">
              </small>
      </table>
  </form>
  </body>
</html>
