<%-- 
    Document   : login
    Created on : 29.05.2012, 21:09:04
    Author     : DIma
--%>

<%@page import="java.util.Vector"%>
<%@page import="Login.UserClass"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
  <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        
    <title>Вход в систему</title>
  </head>
  <body text="#ffffff" bgcolor="#0000ff">
  <br>
  <div align="center">
  <h1>Вход в систему</h1>
  <img src="images/Morion4.jpg">
  <form action="Registration" method="post">
      <%--Пользователь:<br> <input type="text" name="user" size="30"><br>--%>
         Пользователь:<br>
      <select name="user" size="1"  >
          <% 
          UserClass temp = new UserClass();
         Vector userNames = temp.listAllUsers();
          for (int i=0; i<userNames.size();i++){
              Vector temp1=(Vector) userNames.get(i);
              out.print("<option value="+temp1.get(1).toString()+">"+temp1.get(0).toString()+"</option>");
            }
          %>
            </select> <br>
      Пароль: <br> <input type="password" name="password" size="20"><br>
      <p>
      <table>
          <tr>
          <th><small>
              <input type="submit" name="login" value="Войти в систему"> <br>
          </small>
              </th>
          <th><small>
              <input type="submit" name="registration" value="Зарегистрироваться">
              </small>
          </th>
          </tr>
      </table>
  </form>
  <form action="RegistrationBarCode" method="post">
      <%--Пользователь:<br> <input type="text" name="user" size="30"><br>--%>
        
      Личный идентификационный код: <br> <input type="password" name="BarCode" tabindex="1" size="20"><br>
      <p>
     
  </form>   
      <a style="color: white" href="http://10.0.7.14:3000"> Почта </a>  
      </br>
      <a style="color: white" href="GetAddressBook"> Список адресатов </a>  
  </div>
  <br>
  </body>
</html>
