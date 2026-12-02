/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package marker;

/**
 *
 * @author dima
 */
public class SQL_Query {
    
 /**
  * 
  * @return Возвращает запрос SQL Данные для маркировки резонатора
  * С параметром Название номенклатуры
  */   
    public static String getResonatorMarkerData(){
        StringBuilder str =  new StringBuilder("Select n.`наименование`, n.`ТУ`, n.`РКНомер`, mt.`KorpusID`, n.`Корпус`,");
        str.append("mk.`Name`, mk.`Form`, mk.`Size`, mk.`isLogo`, mk.`Scale` , mk.`Type`, mk.`Marker_Text_Pos_ID`,");
        str.append("mtp.`Laser1_Font`,mtp.`Laser2_Font`,mtp.`radius`,mtp.`ScaleXY`,mtp.`StepXY`,mtp.`StepDateXY`,mtp.`Z_pos`,mtp.`Step1XY`,mtp.`VP_Size`,mtp.`OTK_Size`,");
        str.append("mtp.`VP`,mtp.`OTK`,");
        str.append("mt.`Type` as isType, mt.`freq`, mt.`cap`, mt.`climat`, mt.`spcnumber`, mt.`korpus`, mt.`Dop`, mt.`Garmonica`, mt.`DateFormat_1`,");
        str.append("mr.`T_power`, mr.`T_freq`, mr.`T_speed`,  mr.`T_Power_2` ");
        str.append("from nomeklatura_rk as n ");
        str.append("Inner JOIN marker_text as mt ON n.`ТУ`=mt.`TU` and n.`РКНомер`=mt.`TypeID` ");
        str.append("Inner Join marker_regime as mr ON (CASE WHEN n.`Корпус`='0' or n.`Корпус`='10' ");
        str.append("THEN mr.`KorpusID`=mt.`KorpusID` ");
        str.append("ELSE mr.`KorpusID`=n.`Корпус` ");
        str.append("END) ");
        //str.append("INNER JOIN marker_korpus as mk ON (CASE WHEN n.`Корпус`='0' or n.`Корпус`='10' ");
        //str.append("THEN mk.`ID`=mt.`KorpusID` ");
        //str.append("ELSE mk.`ID`=n.`Корпус` ");
        str.append("INNER JOIN marker_korpus as mk ON (CASE WHEN mt.`KorpusID`='0' ");
        str.append("THEN mk.`ID`=n.`Корпус` ");
        str.append("ELSE mk.`ID`=mt.`KorpusID`");
        str.append("END) ");
        str.append("INNER JOIN marker_text_position as mtp ON mk.`Marker_Text_Pos_ID`= mtp.`ID` ");
        str.append("where `номенклатура` = ?");
        return str.toString();
    }
}
