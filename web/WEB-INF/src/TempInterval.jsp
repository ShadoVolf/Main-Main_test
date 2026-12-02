<%-- 
    Document   : Journal
    Created on : 03.12.2012, 11:43:33
    Author     : User
--%>
<%@page import="Login.User"%>
<%@page import="servlets.temperature.GetTempInt"%>
<?xml version="1.0" encoding="WINDOWS-1251" standalone="yes"?>
<%@page import="servlets.GetSpcRq"%>
<%@page import="java.util.Vector"%>
<%@page contentType="text/html;charset=Windows-1251"%>
<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<!DOCTYPE html>
<html>
    <head>
        
        
        
        
         <link href="default1.css" rel="stylesheet" type="text/css" />
        
        
        <link href="layout1.css" rel="stylesheet" type="text/css" />
        
        <link href="menu_long.css" rel="stylesheet" type="text/css" />
        <meta http-equiv="Content-Type" content="text/html; charset=Windows-1251">
                  <script language="JavaScript" type="text/javascript">
/*<![CDATA[*/
var request;
var lrequest;
function createRequest()
{
try {
    request = new XMLHttpRequest();
  } catch (trymicrosoft) {
    try {
      request = new ActiveXObject("Msxml2.XMLHTTP");
    } catch (othermicrosoft) {
      try {
        request = new ActiveXObject("Microsoft.XMLHTTP");
      } catch (failed) {
        request = false;
      }
    }
  }

  if (!request)
    alert("Error initializing XMLHttpRequest!");
}
function clearSelect(oListbox)
{
  for (var i=oListbox.options.length-1; i >= 0; i--)
  {
      oListbox.remove(i);
  }
}

function addOption (oListbox, text, value, isDefaultSelected, isSelected)
{
  var oOption = document.createElement("option");
  oOption.appendChild(document.createTextNode(text));
  oOption.setAttribute("value", value);

  if (isDefaultSelected) oOption.defaultSelected = true;
  else if (isSelected) oOption.selected = true;

  oListbox.appendChild(oOption);
}

function getName() {
  createRequest();
  var Name = document.getElementById("Name").value;
  request.open("Post", "CheckNameTemp", true);
  request.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
  request.onreadystatechange = setCheck;
  request.send("Name="+Name);
  }

 function setCheck()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText;
          var objSel = document.getElementById("Label");
          var objSel1 = document.getElementById("Send");
          if(response=="true"){
          objSel.innerText="Запись разрешена";
          objSel1.style.display='';  
          }
          else {
           objSel.innerText="Имя занято";   
           objSel1.style.display='none'; 
          }
        
 
  }
 }
   
  function addRecord(){
   document.getElementById("addNewRecord").style.display="";  
   document.getElementById("Send").style.display="none";
     
     
 }
 function EditRecord(){
   document.getElementById("editRecord").style.display="";  
   document.getElementById("editTempData").style.display="none";
  
     
 }
 function showData(){
   document.getElementById("editRecord").style.display="";  
   document.getElementById("editTempData").style.display="";
   createRequest();
  var Name = document.getElementById("TempInt").value;
  request.open("Post", "GetTempData", true);
  request.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
  request.onreadystatechange = setData;
  request.send("Name="+Name);
   
 }
 function setData()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("editTemp");
          var objSel1 = document.getElementById("editTime");
          var objSel2 = document.getElementById("editCode");
              objSel.value=response[0];
              objSel1.value=response[1];
              objSel2.value=response[2];
  }
 }
  function hide(){
   document.getElementById("addNewRecord").style.display="none";  
  document.getElementById("editRecord").style.display="none";       
 }
 

 
window.onload = function () {
    document.getElementById("addNewRecord").style.display="none"; 
    document.getElementById("editRecord").style.display="none"; 
    
            };
 
 
</script>
        <title>Температурные интервалы</title>
        
    </head>
    <body>
        <div align="center" >
		<h1>Температуры</h1>
                <%!
        	String getFormattedDate ()
 	{
 	 	SimpleDateFormat sdf = new SimpleDateFormat ("dd.MM.yyyy hh:mm:ss");
 	 	return sdf.format (new Date ());
 	}
                 
              %>
              <%
              User loginuser = (User)session.getAttribute("loginuser");
              %>
		<h2> Добро пожаловать: <%=loginuser.getFName()%>   <%=loginuser.getName()%>  <%=loginuser.getPName()%></h2><br>
                 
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
        </div>
     <br>       

     
 <div id="newmenu" align="center">
		 <ul id="nav">
    <li><a href="index.jsp">Главная</a></li>
    <li><a href="#">Спецификации</a></li>
    <li><a href="#">Номеклатура</a></li>
    <li><a href="#">Протоколы</a></li>
    <li><a href="#">Паспорта</a></li>
    <li><a href="MeasureSelect?Select=1">Назад</a></li>
    <div id="lavalamp"></div>
</ul>
	</div>   
     
        <br>
        <div id="ss1" align="center">
             </br>
          <a class="a_demo_three" href="#" onclick="addRecord();">
                          Добавить  
                        </a>  
                <a>  &nbsp  </a>   
           <a class="a_demo_three1" href="#" onclick="EditRecord();">
                          Редактировать 
                        </a>      
            <a>  &nbsp  </a>   
           <a class="a_demo_three2" href="#" onclick="hide();">
                          Скрыть  
                        </a>       
              
                  
                    <br> 
                    <br>   
                    <br>   
                 <div id="addNewRecord" align="center">
               <form name="NewRecord" action="SetTempInterval" method="POST" id="NewRecord">  
                   Название
                   <input type="text" name="Name"  id="Name" value="" size="30" />
                   
                   <input type="button" value="Проверить" name="take" onclick="getName();"/>
                   <p id="Label"> </p>
                   
                   <br>
                   Температурные точки
                   <input type="text" name="Temp" id="Temp" value="" size="100" />
                   Код
                   <input type="text" name="Code" id="Code" value="" size="10" />
                   Время выдержки
                   <input type="text" name="Time" id="Time" value="" size="10" />
             
                 
                 <br></br>
                  
              <input type="submit" id="Send" value="Записать" name="Send" />    
   
          </form>   
                    </div>
            <div id="editRecord" align="center">    
                <form name="Edit" action="UpdateTempInterval" method="POST" id="editRecordForm">
                 Температурный интервал
                 <select name="TempInt" id="TempInt" onchange="showData();">
                         <% 
                  GetTempInt jr = new GetTempInt();
                 Vector jdatag = jr.get();      
                  out.println("<option value=0>Все</option>");
          for (int i=0; i<jdatag.size();i++){
                Vector jtemp = (Vector)jdatag.get(i);             
                out.println("<option value="+jtemp.get(0).toString()+">"+jtemp.get(1).toString()+"</option>");
            }
          %>   
                 </select>
                 <br>
                 <div id="editTempData">
                   Температурные точки
                   <input type="text" name="editTemp" id="editTemp" value="" size="100" />
                     Код
                   <input type="text" name="editCode" id="editCode" value="" size="10" />
                     Время выдержки
                   <input type="text" name="editTime" id="editTime" value="" size="10" />
                   <br>
                 <input type="submit" value="Записать" name="SendEditRecord" id="SendEditRecord" onclick="EditRecord();"/>  
                 </div>
                </form>
            </div>   
                    <br>
                    <br>
        <table border="1" width="100%">
            <thead>
                <tr>
                    <th >№ </th>
                    <th>Название </th>
                    <th width="30%">Температурные точки </th>
                    <th>Код    </th>
                    <th>Время выдержки </th>
                    <th>Удалить </th>
                </tr>
            </thead>
            <tbody>
                <%
                   GetTempInt jour = new GetTempInt();
                 Vector jdata = jour.get();                                           
                   for (int i=0;i<jdata.size();i++){
                    out.println("<tr>");
                    Vector jtemp = (Vector)jdata.get(i);
                    out.println("<td>"+jtemp.get(0)+"</td>"); 
                    out.println("<td>"+jtemp.get(1)+"</td>"); 
                    out.println("<td>"+jtemp.get(2)+"</td>"); 
                    out.println("<td>"+jtemp.get(3)+"</td>"); 
                    out.println("<td>"+jtemp.get(4)+"</td>"); 
                    out.println("<td> <a href=DeleteTempRow?ID="+jtemp.get(0)+">Удалить</td>");
                    
                    out.println("</tr>");                                        
                   }
                
               %>                                                                
              
            </tbody>
        </table>
                   <br>
                    </br> 
                    
            
               
        </div>  
      
             
    </body>
    
</html>
