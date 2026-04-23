package org.sysnova.hr.model;

import java.util.ArrayList;
import java.util.List;

public class OrganogramNode {
    private MUserExtended employee;
    private OrganogramNode parent;
    private List<OrganogramNode> children;
    private int level;
    private int position;
    
    public OrganogramNode(MUserExtended employee) {
        this.employee = employee;
        this.children = new ArrayList<>();
        this.level = 0;
        this.position = 0;
    }
    
    // Getters and setters
    public MUserExtended getEmployee() { return employee; }
    public void setEmployee(MUserExtended employee) { this.employee = employee; }
    
    public OrganogramNode getParent() { return parent; }
    public void setParent(OrganogramNode parent) { this.parent = parent; }
    
    public List<OrganogramNode> getChildren() { return children; }
    public void addChild(OrganogramNode child) { 
        this.children.add(child);
        child.setParent(this);
    }
    
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    
    public boolean hasChildren() { return !children.isEmpty(); }
    
    public String getEmployeeName() {
        return employee.getName();
    }
    
    public String getEmployeeTitle() {
        return employee.getTitle();
    }
    
    public String getEmployeeEmail() {
        return employee.getEMail();
    }
}
