<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<head>
<meta http-equiv="content-type" content="text/html; charset=utf-8" />
<title>Автоматическое ПСИ</title>
<meta name="keywords" content="" />
<jsp:useBean id="loginuser" class="servlets.User" scope="application"/>
   <% if(loginuser.getAccessLevel()>10 || loginuser.getName()==null){%>
    <META http-equiv="refresh" content="0; URL=login.jsp">
   <%} %>
<meta name="description" content="" />
<link href="default.css" rel="stylesheet" type="text/css" />
<link href="layout.css" rel="stylesheet" type="text/css" />
<link href="menu_long.css" rel="stylesheet" type="text/css" />
</head>
<body>
    <div align="center">
	<div align="center">
		<h1>НПК-2 ПСИ </h1>
                <%!
        	String getFormattedDate ()
 	{
 	 	SimpleDateFormat sdf = new SimpleDateFormat ("dd.MM.yyyy");
 	 	return sdf.format (new Date ());
 	}
              %>
                 
   <div  align="center">
               
                <h2> Добро пожаловать: <%=loginuser.getFName()%>   <%=loginuser.getName()%>  <%=loginuser.getPName()%></h2><br>
                <h2>  
                <div id="time"></div>
<script language="JavaScript">
   <!--
   var pos = document.getElementById("time");
   function time() {
      var today = new Date();
      var day_of_week = ["Воскресенье", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота"];
      var month_of_year = ["Января", "Февраля", "Марта", "Апреля","Май","Июня", "Июля", "Августа", "Сентября", "Октября", "Ноября", "Декабря"];
      var day_ = day_of_week[today.getDay()];
      var date_ = today.getDate();
      var month_ = month_of_year[today.getMonth()];
      var year_ = today.getFullYear();
      var hours_ = today.getHours();
      var min_ = today.getMinutes();
      var sec_ = today.getSeconds();
      var zerom = zeros = '';
      if(min_ < 10) zerom = '0';
      if(sec_ < 10) zeros = '0';
      pos.innerHTML = day_+' '+date_+' '+month_+' '+year_+' г. '+hours_+':'+zerom+min_+':'+zeros+sec_;
   }
   setInterval(time, 1);
   //-->
</script>
                </h2>
                
        
          
       
   </div>             
	</div>
	<div id="newmenu">
		 <ul id="nav">
    <li><a href="index.jsp">Главная</a></li>
    <li><a href="#">Автоматическое ПСИ</a></li>
    <li><a href="#">ПСИ Трансат</a></li>
    <li><a href="psiOld.jsp">Старение</a></li>
    <li><a href="#">Шумы</a></li>
    <li><a href="#">Паразиты</a></li>
    <li><a href="psi_m_Changes.jsp">Изменения</a></li>
    <li><a href="measure.jsp">Назад</a></li>
    <div id="lavalamp"></div>
</ul>
	</div>
    
	<div align="center">
	<p>Модуль ПСИ перенесён в новый веб-портал: <a href="index.html">Открыть портал НПК-2</a>.</p>
	</div>
        
      
	
</div>
        
</body>
</html>
