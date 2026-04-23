/******************************************************************************
 * Product: iDempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2012 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software, you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY, without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program, if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.sysnova.hr.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for T_HR_Recruitment
 *  @author iDempiere (generated) 
 *  @version Release 12
 */
@SuppressWarnings("all")
public interface I_T_HR_Recruitment 
{

    /** TableName=T_HR_Recruitment */
    public static final String Table_Name = "T_HR_Recruitment";

    /** AD_Table_ID=1000100 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Tenant.
	  * Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within tenant
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within tenant
	  */
	public int getAD_Org_ID();

    /** Column name ApprovedPositionNo */
    public static final String COLUMNNAME_ApprovedPositionNo = "ApprovedPositionNo";

	/** Set Number of Approved Position	  */
	public void setApprovedPositionNo (int ApprovedPositionNo);

	/** Get Number of Approved Position	  */
	public int getApprovedPositionNo();

    /** Column name BudgetedPosition */
    public static final String COLUMNNAME_BudgetedPosition = "BudgetedPosition";

	/** Set Budgeted Position	  */
	public void setBudgetedPosition (boolean BudgetedPosition);

	/** Get Budgeted Position	  */
	public boolean isBudgetedPosition();

    /** Column name C_DocType_ID */
    public static final String COLUMNNAME_C_DocType_ID = "C_DocType_ID";

	/** Set Document Type.
	  * Document type or rules
	  */
	public void setC_DocType_ID (int C_DocType_ID);

	/** Get Document Type.
	  * Document type or rules
	  */
	public int getC_DocType_ID();

	public org.compiere.model.I_C_DocType getC_DocType() throws RuntimeException;

    /** Column name Created */
    public static final String COLUMNNAME_Created = "Created";

	/** Get Created.
	  * Date this record was created
	  */
	public Timestamp getCreated();

    /** Column name CreatedBy */
    public static final String COLUMNNAME_CreatedBy = "CreatedBy";

	/** Get Created By.
	  * User who created this records
	  */
	public int getCreatedBy();

    /** Column name DateDoc */
    public static final String COLUMNNAME_DateDoc = "DateDoc";

	/** Set Document Date.
	  * Date of the Document
	  */
	public void setDateDoc (Timestamp DateDoc);

	/** Get Document Date.
	  * Date of the Document
	  */
	public Timestamp getDateDoc();

    /** Column name Department */
    public static final String COLUMNNAME_Department = "Department";

	/** Set Department	  */
	public void setDepartment (String Department);

	/** Get Department	  */
	public String getDepartment();

    /** Column name Description */
    public static final String COLUMNNAME_Description = "Description";

	/** Set Description.
	  * Optional short description of the record
	  */
	public void setDescription (String Description);

	/** Get Description.
	  * Optional short description of the record
	  */
	public String getDescription();

    /** Column name Designation */
    public static final String COLUMNNAME_Designation = "Designation";

	/** Set Designation	  */
	public void setDesignation (String Designation);

	/** Get Designation	  */
	public String getDesignation();

	/** Column name Division_ID */
    public static final String COLUMNNAME_Division_ID = "Division_ID";

	/** Set Division	  */
	public void setDivision_ID (int Division_ID);

	/** Get Division	  */
	public int getDivision_ID();

    /** Column name DocAction */
    public static final String COLUMNNAME_DocAction = "DocAction";

	/** Set Document Action.
	  * The targeted status of the document
	  */
	public void setDocAction (String DocAction);

	/** Get Document Action.
	  * The targeted status of the document
	  */
	public String getDocAction();

    /** Column name DocStatus */
    public static final String COLUMNNAME_DocStatus = "DocStatus";

	/** Set Document Status.
	  * The current status of the document
	  */
	public void setDocStatus (String DocStatus);

	/** Get Document Status.
	  * The current status of the document
	  */
	public String getDocStatus();

    /** Column name DocumentNo */
    public static final String COLUMNNAME_DocumentNo = "DocumentNo";

	/** Set Document No.
	  * Document sequence number of the document
	  */
	public void setDocumentNo (String DocumentNo);

	/** Get Document No.
	  * Document sequence number of the document
	  */
	public String getDocumentNo();

    /** Column name Education_Level */
    public static final String COLUMNNAME_Education_Level = "Education_Level";

	/** Set Education_Level	  */
	public void setEducation_Level (String Education_Level);

	/** Get Education_Level	  */
	public String getEducation_Level();

    /** Column name EmployeeCategories */
    public static final String COLUMNNAME_EmployeeCategories = "EmployeeCategories";

	/** Set Employee Categories	  */
	public void setEmployeeCategories (String EmployeeCategories);

	/** Get Employee Categories	  */
	public String getEmployeeCategories();

    /** Column name EmployeeID */
    public static final String COLUMNNAME_EmployeeID = "EmployeeID";

	/** Set Employee ID	  */
	public void setEmployeeID (String EmployeeID);

	/** Get Employee ID	  */
	public String getEmployeeID();

    /** Column name ExistingEmployeeNo */
    public static final String COLUMNNAME_ExistingEmployeeNo = "ExistingEmployeeNo";

	/** Set Existing Employee in The Same Position	  */
	public void setExistingEmployeeNo (int ExistingEmployeeNo);

	/** Get Existing Employee in The Same Position	  */
	public int getExistingEmployeeNo();

    /** Column name Experience */
    public static final String COLUMNNAME_Experience = "Experience";

	/** Set Preferred Experience Area	  */
	public void setExperience (String Experience);

	/** Get Preferred Experience Area	  */
	public String getExperience();

    /** Column name HR_Department_ID */
    public static final String COLUMNNAME_HR_Department_ID = "HR_Department_ID";

	/** Set Payroll Department	  */
	public void setHR_Department_ID (int HR_Department_ID);

	/** Get Payroll Department	  */
	public int getHR_Department_ID();

	public org.eevolution.model.I_HR_Department getHR_Department() throws RuntimeException;

    /** Column name HR_Department_Parent_ID */
    public static final String COLUMNNAME_HR_Department_Parent_ID = "HR_Department_Parent_ID";

	/** Set Parent Department	  */
	public void setHR_Department_Parent_ID (int HR_Department_Parent_ID);

	/** Get Parent Department	  */
	public int getHR_Department_Parent_ID();

	public org.eevolution.model.I_HR_Department getHR_Department_Parent() throws RuntimeException;

    /** Column name HR_Employee_Group */
    public static final String COLUMNNAME_HR_Employee_Group = "HR_Employee_Group";

	/** Set Employee Categories	  */
	public void setHR_Employee_Group (String HR_Employee_Group);

	/** Get Employee Categories	  */
	public String getHR_Employee_Group();

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws RuntimeException;

    /** Column name Help */
    public static final String COLUMNNAME_Help = "Help";

	/** Set Comment/Help.
	  * Comment or Hint
	  */
	public void setHelp (String Help);

	/** Get Comment/Help.
	  * Comment or Hint
	  */
	public String getHelp();

    /** Column name IsActive */
    public static final String COLUMNNAME_IsActive = "IsActive";

	/** Set Active.
	  * The record is active in the system
	  */
	public void setIsActive (boolean IsActive);

	/** Get Active.
	  * The record is active in the system
	  */
	public boolean isActive();

    /** Column name IsApproved */
    public static final String COLUMNNAME_IsApproved = "IsApproved";

	/** Set Approved.
	  * Indicates if this document requires approval
	  */
	public void setIsApproved (boolean IsApproved);

	/** Get Approved.
	  * Indicates if this document requires approval
	  */
	public boolean isApproved();

    /** Column name JobLocation */
    public static final String COLUMNNAME_JobLocation = "JobLocation";

	/** Set Job Location	  */
	public void setJobLocation (String JobLocation);

	/** Get Job Location	  */
	public String getJobLocation();

    /** Column name MajorSubject */
    public static final String COLUMNNAME_MajorSubject = "MajorSubject";

	/** Set MajorSubject	  */
	public void setMajorSubject (String MajorSubject);

	/** Get MajorSubject	  */
	public String getMajorSubject();

    /** Column name MaxAge */
    public static final String COLUMNNAME_MaxAge = "MaxAge";

	/** Set Maximum Age	  */
	public void setMaxAge (int MaxAge);

	/** Get Maximum Age	  */
	public int getMaxAge();

    /** Column name MaxValue */
    public static final String COLUMNNAME_MaxValue = "MaxValue";

	/** Set Max Value	  */
	public void setMaxValue (BigDecimal MaxValue);

	/** Get Max Value	  */
	public BigDecimal getMaxValue();

    /** Column name MinAge */
    public static final String COLUMNNAME_MinAge = "MinAge";

	/** Set Minimum Age	  */
	public void setMinAge (int MinAge);

	/** Get Minimum Age	  */
	public int getMinAge();

    /** Column name MinValue */
    public static final String COLUMNNAME_MinValue = "MinValue";

	/** Set Min Value	  */
	public void setMinValue (BigDecimal MinValue);

	/** Get Min Value	  */
	public BigDecimal getMinValue();

    /** Column name OfficeLocation */
    public static final String COLUMNNAME_OfficeLocation = "OfficeLocation";

	/** Set Office Location	  */
	public void setOfficeLocation (String OfficeLocation);

	/** Get Office Location	  */
	public String getOfficeLocation();

    /** Column name Organization */
    public static final String COLUMNNAME_Organization = "Organization";

	/** Set Organization	  */
	public void setOrganization (String Organization);

	/** Get Organization	  */
	public String getOrganization();

    /** Column name Others */
    public static final String COLUMNNAME_Others = "Others";

	/** Set Others	  */
	public void setOthers (String Others);

	/** Get Others	  */
	public String getOthers();

    /** Column name PositionRequestReason */
    public static final String COLUMNNAME_PositionRequestReason = "PositionRequestReason";

	/** Set Position Request Reason	  */
	public void setPositionRequestReason (String PositionRequestReason);

	/** Get Position Request Reason	  */
	public String getPositionRequestReason();

    /** Column name PresentRequirementNo */
    public static final String COLUMNNAME_PresentRequirementNo = "PresentRequirementNo";

	/** Set Number Of Present Requirement	  */
	public void setPresentRequirementNo (int PresentRequirementNo);

	/** Get Number Of Present Requirement	  */
	public int getPresentRequirementNo();

    /** Column name Processed */
    public static final String COLUMNNAME_Processed = "Processed";

	/** Set Processed.
	  * The document has been processed
	  */
	public void setProcessed (boolean Processed);

	/** Get Processed.
	  * The document has been processed
	  */
	public boolean isProcessed();

    /** Column name Processing */
    public static final String COLUMNNAME_Processing = "Processing";

	/** Set Process Now	  */
	public void setProcessing (boolean Processing);

	/** Get Process Now	  */
	public boolean isProcessing();

    /** Column name ProfessionalDegree */
    public static final String COLUMNNAME_ProfessionalDegree = "ProfessionalDegree";

	/** Set Professional Degree	  */
	public void setProfessionalDegree (String ProfessionalDegree);

	/** Get Professional Degree	  */
	public String getProfessionalDegree();

    /** Column name ProposedPosition */
    public static final String COLUMNNAME_ProposedPosition = "ProposedPosition";

	/** Set Proposed Position	  */
	public void setProposedPosition (String ProposedPosition);

	/** Get Proposed Position	  */
	public String getProposedPosition();

    /** Column name ReasonforRequest */
    public static final String COLUMNNAME_ReasonforRequest = "ReasonforRequest";

	/** Set Reason for Request	  */
	public void setReasonforRequest (byte[] ReasonforRequest);

	/** Get Reason for Request	  */
	public byte[] getReasonforRequest();

    /** Column name Region_ID */
    public static final String COLUMNNAME_Region_ID = "Region_ID";

	/** Set Region	  */
	public void setRegion_ID (int Region_ID);

	/** Get Region	  */
	public int getRegion_ID();

	public org.compiere.model.I_C_SalesRegion getRegion() throws RuntimeException;

    /** Column name ReplaceEmployee */
    public static final String COLUMNNAME_ReplaceEmployee = "ReplaceEmployee";

	/** Set Replace Employee ID	  */
	public void setReplaceEmployee (String ReplaceEmployee);

	/** Get Replace Employee ID	  */
	public String getReplaceEmployee();

    /** Column name ReplacedEmployeeInfo */
    public static final String COLUMNNAME_ReplacedEmployeeInfo = "ReplacedEmployeeInfo";

	/** Set Replaced Employee Info	  */
	public void setReplacedEmployeeInfo (String ReplacedEmployeeInfo);

	/** Get Replaced Employee Info	  */
	public String getReplacedEmployeeInfo();

    /** Column name ReportTo_ID */
    public static final String COLUMNNAME_ReportTo_ID = "ReportTo_ID";

	/** Set Report To	  */
	public void setReportTo_ID (int ReportTo_ID);

	/** Get Report To	  */
	public int getReportTo_ID();

	public org.eevolution.model.I_HR_Employee getReportTo() throws RuntimeException;

    /** Column name Skills */
    public static final String COLUMNNAME_Skills = "Skills";

	/** Set Skills	  */
	public void setSkills (String Skills);

	/** Get Skills	  */
	public String getSkills();

    /** Column name Subject */
    public static final String COLUMNNAME_Subject = "Subject";

	/** Set Subject.
	  * Email Message Subject
	  */
	public void setSubject (String Subject);

	/** Get Subject.
	  * Email Message Subject
	  */
	public String getSubject();

    /** Column name Supervisor_ID */
    public static final String COLUMNNAME_Supervisor_ID = "Supervisor_ID";

	/** Set Supervisor.
	  * Supervisor for this user/organization - used for escalation and approval
	  */
	public void setSupervisor_ID (int Supervisor_ID);

	/** Get Supervisor.
	  * Supervisor for this user/organization - used for escalation and approval
	  */
	public int getSupervisor_ID();

	public org.compiere.model.I_AD_User getSupervisor() throws RuntimeException;

    /** Column name T_BusinessUnit_ID */
    public static final String COLUMNNAME_T_BusinessUnit_ID = "T_BusinessUnit_ID";

	/** Set Business Unit	  */
	public void setT_BusinessUnit_ID (int T_BusinessUnit_ID);

	/** Get Business Unit	  */
	public int getT_BusinessUnit_ID();


    /** Column name T_HR_InterviewerPool_ID */
    public static final String COLUMNNAME_T_HR_InterviewerPool_ID = "T_HR_InterviewerPool_ID";

	/** Set Interviewer Pool	  */
	public void setT_HR_InterviewerPool_ID (int T_HR_InterviewerPool_ID);

	/** Get Interviewer Pool	  */
	public int getT_HR_InterviewerPool_ID();


    /** Column name T_HR_Recruitment_ID */
    public static final String COLUMNNAME_T_HR_Recruitment_ID = "T_HR_Recruitment_ID";

	/** Set HR Recruitment	  */
	public void setT_HR_Recruitment_ID (int T_HR_Recruitment_ID);

	/** Get HR Recruitment	  */
	public int getT_HR_Recruitment_ID();

    /** Column name T_HR_Recruitment_UU */
    public static final String COLUMNNAME_T_HR_Recruitment_UU = "T_HR_Recruitment_UU";

	/** Set T_HR_Recruitment_UU	  */
	public void setT_HR_Recruitment_UU (String T_HR_Recruitment_UU);

	/** Get T_HR_Recruitment_UU	  */
	public String getT_HR_Recruitment_UU();

    /** Column name Updated */
    public static final String COLUMNNAME_Updated = "Updated";

	/** Get Updated.
	  * Date this record was updated
	  */
	public Timestamp getUpdated();

    /** Column name UpdatedBy */
    public static final String COLUMNNAME_UpdatedBy = "UpdatedBy";

	/** Get Updated By.
	  * User who updated this records
	  */
	public int getUpdatedBy();

    /** Column name User2_ID */
    public static final String COLUMNNAME_User2_ID = "User2_ID";

	/** Set User Element List 2.
	  * User defined list element #2
	  */
	public void setUser2_ID (int User2_ID);

	/** Get User Element List 2.
	  * User defined list element #2
	  */
	public int getUser2_ID();

	public org.compiere.model.I_C_ElementValue getUser2() throws RuntimeException;

    /** Column name VacancyNo */
    public static final String COLUMNNAME_VacancyNo = "VacancyNo";

	/** Set Vacancy No	  */
	public void setVacancyNo (int VacancyNo);

	/** Get Vacancy No	  */
	public int getVacancyNo();

    /** Column name VacantPositionNo */
    public static final String COLUMNNAME_VacantPositionNo = "VacantPositionNo";

	/** Set Number Of Vacant Position	  */
	public void setVacantPositionNo (int VacantPositionNo);

	/** Get Number Of Vacant Position	  */
	public int getVacantPositionNo();

    /** Column name Zone_ID */
    public static final String COLUMNNAME_Zone_ID = "Zone_ID";

	/** Set Zone	  */
	public void setZone_ID (int Zone_ID);

	/** Get Zone	  */
	public int getZone_ID();

	public org.compiere.model.I_C_SalesRegion getZone() throws RuntimeException;

    /** Column name processedon */
    public static final String COLUMNNAME_processedon = "processedon";

	/** Set processedon	  */
	public void setprocessedon (BigDecimal processedon);

	/** Get processedon	  */
	public BigDecimal getprocessedon();
}
