package org.sysnova.hr.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;

import org.compiere.model.MUser;
import org.compiere.util.DB;

public class MUserExtended extends MUser {
    
    private static final long serialVersionUID = 1L;
    
    public MUserExtended(Properties ctx, int AD_User_ID, String trxName) {
        super(ctx, AD_User_ID, trxName);
    }
    
    public MUserExtended(Properties ctx, ResultSet rs, String trxName) {
        super(ctx, rs, trxName);
    }
    
    // Get supervisor
    public MUserExtended getSupervisor() {
        int supervisorId = get_ValueAsInt("Supervisor_ID");
        if (supervisorId > 0) {
            return new MUserExtended(getCtx(), supervisorId, get_TrxName());
        }
        return null;
    }
    
    // Get direct subordinates
    public List<MUserExtended> getSubordinates() {
        List<MUserExtended> subordinates = new ArrayList<>();
        String sql = "SELECT * FROM AD_User WHERE Supervisor_ID = ? AND IsActive = 'Y'";
        
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = DB.prepareStatement(sql, get_TrxName());
            pstmt.setInt(1, getAD_User_ID());
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                subordinates.add(new MUserExtended(getCtx(), rs, get_TrxName()));
            }
        } catch (SQLException e) {
            log.log(Level.SEVERE, sql, e);
        } finally {
            DB.close(rs, pstmt);
        }
        
        return subordinates;
    }
    
    // Get all subordinates recursively
    public List<MUserExtended> getAllSubordinates() {
        List<MUserExtended> allSubordinates = new ArrayList<>();
        List<MUserExtended> directSubordinates = getSubordinates();
        
        for (MUserExtended subordinate : directSubordinates) {
            allSubordinates.add(subordinate);
            allSubordinates.addAll(subordinate.getAllSubordinates());
        }
        
        return allSubordinates;
    }
    
    // Get hierarchy level
    public int getHierarchyLevel() {
        int level = 0;
        MUserExtended supervisor = getSupervisor();
        
        while (supervisor != null) {
            level++;
            supervisor = supervisor.getSupervisor();
        }
        
        return level;
    }
    
    // Check if user is top level (CEO/President)
    public boolean isTopLevel() {
        return getSupervisor() == null;
    }
}
