/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.psijournal;

import java.sql.SQLException;
import java.util.Vector;
import servlets.service.GetElementByID;

/**
 *
 * @author User
 */
public class GetBarCode_Data {
    
    public Vector Get(String BarCode) throws SQLException{
        Vector out = new Vector(3);
        Vector temp= new Vector();
        GetElementByID t = new GetElementByID("MSSql","мск");
        Vector Fields = new Vector();
        Fields.addElement("мскРеал");
        Fields.addElement("КодНоменклатуры");
        temp=t.getRow(BarCode, "мск", Fields);
        GetElementByID t1=  new GetElementByID("MSSql","Номенклатура");
        Vector Fields1= new Vector();
        Fields1.addElement("наименование");
        Fields1.addElement("РКНомер");
        Vector TypeRK=t1.getRow(temp.get(1).toString(),"номенклатура",Fields1);
        GetElementByID t2=  new GetElementByID("MSSql","НомРКНомера");
        String type=t2.get(TypeRK.get(1).toString(), "НомерРК", "код");
        out.addElement(BarCode);
        out.addElement(temp.get(0).toString());
        out.addElement(temp.get(1).toString());
        out.addElement(TypeRK.get(0).toString());
        out.addElement(TypeRK.get(1).toString());
        out.addElement(type);
        return out;
    }
    public Vector GetByText(String BarCode) throws SQLException{
        Vector out = new Vector(3);
        Vector temp= new Vector();
        GetElementByID t = new GetElementByID("MSSql","мск");
        Vector Fields = new Vector();
        Fields.addElement("мск");
        
        Fields.addElement("КодНоменклатуры");
        temp=t.getRow(BarCode, "мскРеал", Fields);
        GetElementByID t1=  new GetElementByID("MSSql","Номенклатура");
        Vector Fields1= new Vector();
        Fields1.addElement("наименование");
        Fields1.addElement("РКНомер");
        Vector TypeRK=t1.getRow(temp.get(1).toString(),"номенклатура",Fields1);
        GetElementByID t2=  new GetElementByID("MSSql","НомРКНомера");
        String type=t2.get(TypeRK.get(1).toString(), "НомерРК", "код");
        out.addElement(temp.get(0).toString());
        out.addElement(BarCode);
        out.addElement(temp.get(1).toString());
        out.addElement(TypeRK.get(0).toString());
        out.addElement(TypeRK.get(1).toString());
        out.addElement(type);
        return out;
    }
    
}
