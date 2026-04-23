package org.sysnova.hr.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.logging.Level;

import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.sysnova.hr.model.MUserExtended;
import org.sysnova.hr.model.OrganogramNode;

public class OrganogramBuilder {
    
    private Properties ctx;
    private String trxName;
    
    public OrganogramBuilder(Properties ctx, String trxName) {
        this.ctx = ctx;
        this.trxName = trxName;
    }
    
    /**
     * Build complete organization hierarchy
     */
    public List<OrganogramNode> buildOrganogram() {
        Map<Integer, OrganogramNode> nodeMap = new HashMap<>();
        List<OrganogramNode> rootNodes = new ArrayList<>();
        
        // Get all active employees
        String sql = "SELECT * FROM AD_User WHERE IsActive = 'Y' ORDER BY Name";
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            pstmt = DB.prepareStatement(sql, trxName);
            rs = pstmt.executeQuery();
            
            // Create nodes for all employees
            while (rs.next()) {
                MUserExtended user = new MUserExtended(ctx, rs, trxName);
                OrganogramNode node = new OrganogramNode(user);
                nodeMap.put(user.getAD_User_ID(), node);
            }
            
            // Build hierarchy relationships
            for (OrganogramNode node : nodeMap.values()) {
                MUserExtended supervisor = node.getEmployee().getSupervisor();
                
                if (supervisor != null) {
                    OrganogramNode supervisorNode = nodeMap.get(supervisor.getAD_User_ID());
                    if (supervisorNode != null) {
                        supervisorNode.addChild(node);
                    }
                } else {
                    // This is a root node (top-level employee)
                    rootNodes.add(node);
                }
            }
            
            // Calculate levels and positions
            for (OrganogramNode rootNode : rootNodes) {
                calculateLevelsAndPositions(rootNode, 0);
            }
            
        } catch (SQLException e) {
            CLogger.get().log(Level.SEVERE, sql, e);
        } finally {
            DB.close(rs, pstmt);
        }
        
        return rootNodes;
    }
    
    /**
     * Build hierarchy for specific employee and their subordinates
     */
    public OrganogramNode buildSubOrganogram(int employeeId) {
        MUserExtended employee = new MUserExtended(ctx, employeeId, trxName);
        OrganogramNode rootNode = new OrganogramNode(employee);
        
        buildSubordinateTree(rootNode);
        calculateLevelsAndPositions(rootNode, 0);
        
        return rootNode;
    }
    
    private void buildSubordinateTree(OrganogramNode parentNode) {
        List<MUserExtended> subordinates = parentNode.getEmployee().getSubordinates();
        
        for (MUserExtended subordinate : subordinates) {
            OrganogramNode childNode = new OrganogramNode(subordinate);
            parentNode.addChild(childNode);
            
            // Recursively build subordinate trees
            buildSubordinateTree(childNode);
        }
    }
    
    private void calculateLevelsAndPositions(OrganogramNode node, int level) {
        node.setLevel(level);
        
        List<OrganogramNode> children = node.getChildren();
        for (int i = 0; i < children.size(); i++) {
            OrganogramNode child = children.get(i);
            child.setPosition(i);
            calculateLevelsAndPositions(child, level + 1);
        }
    }
    
    /**
     * Get hierarchy path from employee to top
     */
    public List<MUserExtended> getHierarchyPath(int employeeId) {
        List<MUserExtended> path = new ArrayList<>();
        MUserExtended current = new MUserExtended(ctx, employeeId, trxName);
        
        while (current != null) {
            path.add(0, current); // Add to beginning
            current = current.getSupervisor();
        }
        
        return path;
    }
    
    /**
     * Find common supervisor of two employees
     */
    public MUserExtended findCommonSupervisor(int employeeId1, int employeeId2) {
        List<MUserExtended> path1 = getHierarchyPath(employeeId1);
        List<MUserExtended> path2 = getHierarchyPath(employeeId2);
        
        MUserExtended commonSupervisor = null;
        int minLength = Math.min(path1.size(), path2.size());
        
        for (int i = 0; i < minLength; i++) {
            if (path1.get(i).getAD_User_ID() == path2.get(i).getAD_User_ID()) {
                commonSupervisor = path1.get(i);
            } else {
                break;
            }
        }
        
        return commonSupervisor;
    }
}
