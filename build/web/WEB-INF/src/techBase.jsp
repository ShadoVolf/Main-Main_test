<%-- 
    Document   : Journal
    Created on : 03.12.2012, 11:43:33
    Author     : User
--%>
<%@page import="servlets.User"%>
<%@page import="servlets.psijournal.GetPsiMachine"%>
<%@page import="servlets.psijournal.GetBrakParameters"%>
<%@page import="servlets.psijournal.GetMSKRQ"%>
<%@page import="servlets.psijournal.GetPsiJournal"%>
<%@page import="servlets.psijournal.GetPsiDate"%>
<?xml version="1.0" encoding="WINDOWS-1251" standalone="yes"?>
<%@page import="servlets.GetSpcRq"%>
<%@page import="servlets.GetTypeRq"%>
<%@page import="java.util.Vector"%>
<%@page import="servlets.ListUsers"%>
<%@page contentType="text/html;charset=Windows-1251"%>
<%@page import="java.util.Date"%>
<%@page import="java.text.SimpleDateFormat"%>
<!DOCTYPE html>
<html>
    <head>
        
        
        <jsp:useBean id="psijournal" class="servlets.psijournal.PsiJournalBean" scope="application"/>
        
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

function getType() {
  createRequest();
  var Type = document.getElementById("Type").value;
  var url ="GetSpcRQ?Type=" + escape(Type);
  request.open("GET", url, true);
  request.onreadystatechange = setSpc;
  request.send(null);
  }
function getTypePlus() {
  createRequest();
  var Type = document.getElementById("TypePlus").value;
  var url ="GetSpcRQ?Type=" + escape(Type);
  request.open("GET", url, true);
  request.onreadystatechange = setSpcPlus;
  request.send(null);
  }  
function getYear() {
  createRequest();
  var Year = document.getElementById("Year").value;
  var url ="GetDatePsiServlet?Year=" + escape(Year)+"& Mounth=0";
  request.open("GET", url, true);
  request.onreadystatechange = setMounth;
  request.send(null);
  }
  function getMounth() {
  createRequest();
  var Mounth = document.getElementById("Mounth").value;
  var Year = document.getElementById("Year").value;
  var url ="GetDatePsiServlet?Year=" + escape(Year)+"&Mounth="+escape(Mounth);
  request.open("GET", url, true);
  request.onreadystatechange = setDate;
  request.send(null);
  }
   function getSpcPlus() {
  createRequest();
  var SpcPlus= document.getElementById("SpcPlus").value;
    var url ="GetMskReal?Spc=" + escape(SpcPlus);
  request.open("GET", url, true);
  request.onreadystatechange = setMSK;
  request.send(null);
  }
    function getMskPlus() {
  createRequest();
  var SpcPlus1= document.getElementById("SpcPlus").value;
    var url ="GetBrakTypeServlet?Spc=" + escape(SpcPlus1);
    for (var i=1;i<15;i++){
      var elIDN1="N"+i;
      var elIDCount1="Count"+i;
      document.getElementById(elIDN1).style.display="none";
      document.getElementById(elIDCount1).style.display="none";
    }
  request.open("GET", url, true);
  request.onreadystatechange = setBrak;
  request.send(null);
  }
  
  function setDate()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("Date");
          clearSelect(objSel);
          for(var i=0; i<response.length;i++){
           addOption(objSel,response[i],response[i]);   
          }
 
  }
 } 
  function setMounth()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("Mounth");
          clearSelect(objSel);
          for(var i=0; i<response.length;i++){
           addOption(objSel,response[i],response[i]);   
          }
 
  }
 } 
 function setSpc()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("Spc");
          clearSelect(objSel);
          for(var i=0; i<response.length/2;i++){
           addOption(objSel,response[2*i+1],response[2*i]);   
          }
 
  }
 }
  function setSpcPlus()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("SpcPlus");
          clearSelect(objSel);
          for(var i=0; i<response.length/2;i++){
           addOption(objSel,response[2*i+1],response[2*i]);   
          }
 
  }
 }
   function setMSK()
 {
     
  if (request.readyState == 4){
      	  var response = request.responseText.split("|");
          var objSel = document.getElementById("MSKPlus");
          clearSelect(objSel);
          for(var i=0; i<response.length/2;i++){
           addOption(objSel,response[2*i+1],response[2*i]);   
          }
 
  }
 }
    function setBrak()
 {
     
  if (request.readyState == 4){
      document.getElementById("count").style.display="";
      	  var response = request.responseText.split("|");
          for (var j=1;j<response.length/2;j++){
          var elIDN="N"+j;   
           var objSel = document.getElementById(elIDN);
          clearSelect(objSel);
          for(var i=0; i<response.length/2;i++){
           addOption(objSel,response[2*i+1],response[2*i]);   
          }
        }
        for (var k=2;k<15;k++){
            var t="N"+k;
            var t1="Count"+k;
            document.getElementById(t).style.display='none';
        document.getElementById(t1).style.display='none';
        }
        document.getElementById("N1").style.display='';
        document.getElementById("Count1").style.display='';  

  }
 }
 function create( name, attributes ) {
  var el = document.createElement( name );
  if ( typeof attributes == 'object' ) {
    for ( var i in attributes ) {
      el.setAttribute( i, attributes[i] );

      if ( i.toLowerCase() == 'class' ) {
        el.className = attributes[i];  // for IE compatibility

      } else if ( i.toLowerCase() == 'style' ) {
        el.style.cssText = attributes[i]; // for IE compatibility
      }
    }
  }
  for ( var i = 2; i<arguments.length; i++ ) {
    var val = arguments[i];
    if ( typeof val == 'string' ) { val = document.createTextNode( val ) };
    el.appendChild( val );
  }
  return el;
}
 function addRecord(){
   document.getElementById("addNew").style.display="";  
   
     
     
 }
  function hide(){
   document.getElementById("addNew").style.display="none";  
    document.getElementById("BarCode").style.display="none";
    document.getElementById("filtr").style.display="none";
    document.getElementById("count").style.display="none";
     
 }
 function addCode(){
   document.getElementById("BarCode").style.display="";  
     
     
 }
 function addFiltr(){
   document.getElementById("filtr").style.display="";  
     
     
 }
 function addCountB(){
     for (var i=1; i<15;i++){
         var elIDN1="N"+i;
         var elIDCount1="Count"+i;
         var vf=document.getElementById(elIDCount1).value;
         if (vf>0){
             elIDN1="N"+(i+1);
             elIDCount1="Count"+(i+1);
          document.getElementById(elIDN1).style.display="";  
          document.getElementById(elIDCount1).style.display="";
         }
     }
     var vf=document.getElementById(elementId)
   document.getElementById("filtr").style.display="";  
     
     
 }

 
 
</script>
        <title>База данных запчастей</title>
        
    </head>
    <body>
        <div align="center" >
		<h1>Техническая база данных</h1>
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
    <li><a href="#">Журнал Тех обслуживания</a></li>
    <li><a href="#">Запчасти</a></li>
    <li><a href="#">Заказано</a></li>
    <li><a href="index.jsp">Назад</a></li>
    <div id="lavalamp"></div>
</ul>
 </div>
               
    </body>
    
</html>
