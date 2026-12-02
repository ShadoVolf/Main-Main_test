/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package servlets.Statistic;

import Admin.DB.Connect.Connect;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;


/**
 *
 * @author dima
 */
public class ParametersList {
    
    public static HashMap get(){
        HashMap result = new HashMap();
        try {
            Connection base=Connect.getConnection("mySql");
            String sql="Select * from psi_codificator order by ID";
            Statement st = base.createStatement();
            ResultSet rs =st.executeQuery(sql);
            while (rs.next()){
                result.put(rs.getString("Name"), rs.getString("Parametr"));
            }
            st.close();
        } catch (SQLException ex) {
            Logger.getLogger(ParametersList.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        return result;
    }
}
