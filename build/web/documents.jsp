<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<head>
<meta http-equiv="content-type" content="text/html; charset=utf-8" />
<title>Документы</title>
<meta name="keywords" content="" />
<jsp:useBean id="loginuser" class="Login.User" scope="application"/>
   <% if(loginuser.getAccessLevel()>5 || loginuser.getName()==null){%>
    <META http-equiv="refresh" content="0; URL=login.jsp">
   <%} %>
<meta name="description" content="" />
<link href="default.css" rel="stylesheet" type="text/css" />
<link href="style.css" rel="stylesheet" type="text/css" />
</head>
<body>
<div id="wrapper">
	<div id="header">
		<h1>НПК-2 </h1>
                <%!
        	String getFormattedDate ()
 	{
 	 	SimpleDateFormat sdf = new SimpleDateFormat ("dd.MM.yyyy hh:mm:ss");
 	 	return sdf.format (new Date ());
 	}
              %>
              
   <div  align="center">
                <h2> Добро пожаловать: <%=loginuser.getFName()%>   <%=loginuser.getName()%>  <%=loginuser.getPName()%></h2><br>
                <h3>  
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
                
                </h3>
   </div>             
	</div>
	<div id="newmenu" >
<ul class="nav">
    <li><a  href="index.jsp">Главная</a>
        
    </li>
         
    <li><a  href="#">Поиск</a>
        <ul class="subs">
            
            
        </ul>
    </li>
    <li><a  href="#">Документы</a>
        <ul class="subs">
            <li><a href="documents.jsp">Документы</a></li>
            <li><a href="changes.jsp">Изменения</a></li>
            <li><a href="tu.jsp">ТУ</a></li>
            <li><a href="#">Спецификации</a></li>
            <li><a href="#">Контрольные карты</a></li>
            <li><a href="#">Технологические карты</a></li>
            <li><a href="#">Инструкции</a></li>
            <li><a href="software.jsp">Отчеты</a></li>
            <li><a href="software.jsp">Планы работ</a></li>
        </ul>
    </li>
    <li><a  href="#">Библиотека</a>
        <ul class="subs">
            <li><a href="software.jsp">Книги</a></li>
            <li><a href="#">Семинары</a></li>
            <li><a href="#">Презентации</a></li>
            <li><a href="#">Описания</a></li>
            <li><a href="#">Конференции</a></li>
                   </ul>
    </li>
    
    
</ul>
	</div>
    
	<div id="content">
		<div id="colOne">
			<h2>Здесь можно посмотреть документацию</h2>
			<p> Последние изменения <p>
			<ul>
				<li><a href="#"></a></li>
				<li><a href="#"></a></li>
				<li><a href="#"></a></li>
				<li><a href="#"></a></li>
				<li><a href="#"></a></li>
			</ul>
			
		</div>
	  <div id="colTwo">
			<h2>Информация</h2>
			<p>Для работы некотрых элементов сайта необходимо установить дополнительное <a href="software.jsp"><strong>программное обеспечение</strong></a><p>
			</ul>
		</div>
		<div style="clear: both;">&nbsp;</div>
	</div>
	<div id="footer">
		
	</div>
</div>
</body>
</html>
