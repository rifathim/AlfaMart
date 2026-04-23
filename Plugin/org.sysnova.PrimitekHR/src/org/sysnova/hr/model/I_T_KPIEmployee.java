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

/** Generated Interface for T_KPIEmployee
 *  @author iDempiere (generated) 
 *  @version Release 12
 */
@SuppressWarnings("all")
public interface I_T_KPIEmployee 
{

    /** TableName=T_KPIEmployee */
    public static final String Table_Name = "T_KPIEmployee";

    /** AD_Table_ID=1000142 */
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

    /** Column name AppraiseeComment */
    public static final String COLUMNNAME_AppraiseeComment = "AppraiseeComment";

	/** Set AppraiseeComment	  */
	public void setAppraiseeComment (String AppraiseeComment);

	/** Get AppraiseeComment	  */
	public String getAppraiseeComment();

    /** Column name AppraiseeTraining */
    public static final String COLUMNNAME_AppraiseeTraining = "AppraiseeTraining";

	/** Set AppraiseeTraining	  */
	public void setAppraiseeTraining (String AppraiseeTraining);

	/** Get AppraiseeTraining	  */
	public String getAppraiseeTraining();

    /** Column name AppraiserComment */
    public static final String COLUMNNAME_AppraiserComment = "AppraiserComment";

	/** Set AppraiserComment	  */
	public void setAppraiserComment (String AppraiserComment);

	/** Get AppraiserComment	  */
	public String getAppraiserComment();

    /** Column name AppraiserProposal */
    public static final String COLUMNNAME_AppraiserProposal = "AppraiserProposal";

	/** Set AppraiserProposal	  */
	public void setAppraiserProposal (String AppraiserProposal);

	/** Get AppraiserProposal	  */
	public String getAppraiserProposal();

    /** Column name ApraiserComments */
    public static final String COLUMNNAME_ApraiserComments = "ApraiserComments";

	/** Set ApraiserComments	  */
	public void setApraiserComments (String ApraiserComments);

	/** Get ApraiserComments	  */
	public String getApraiserComments();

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

    /** Column name DateFrom */
    public static final String COLUMNNAME_DateFrom = "DateFrom";

	/** Set Date From.
	  * Starting date for a range
	  */
	public void setDateFrom (Timestamp DateFrom);

	/** Get Date From.
	  * Starting date for a range
	  */
	public Timestamp getDateFrom();

    /** Column name DateTo */
    public static final String COLUMNNAME_DateTo = "DateTo";

	/** Set Date To.
	  * End date of a date range
	  */
	public void setDateTo (Timestamp DateTo);

	/** Get Date To.
	  * End date of a date range
	  */
	public Timestamp getDateTo();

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

    /** Column name HR_Department_ID */
    public static final String COLUMNNAME_HR_Department_ID = "HR_Department_ID";

	/** Set Payroll Department	  */
	public void setHR_Department_ID (int HR_Department_ID);

	/** Get Payroll Department	  */
	public int getHR_Department_ID();

	public org.eevolution.model.I_HR_Department getHR_Department() throws RuntimeException;

    /** Column name HR_EmployeeApraiser_ID */
    public static final String COLUMNNAME_HR_EmployeeApraiser_ID = "HR_EmployeeApraiser_ID";

	/** Set HR_EmployeeApraiser_ID	  */
	public void setHR_EmployeeApraiser_ID (int HR_EmployeeApraiser_ID);

	/** Get HR_EmployeeApraiser_ID	  */
	public int getHR_EmployeeApraiser_ID();

	public org.eevolution.model.I_HR_Employee getHR_EmployeeApraiser() throws RuntimeException;

    /** Column name HR_EmployeeReviewer_ID */
    public static final String COLUMNNAME_HR_EmployeeReviewer_ID = "HR_EmployeeReviewer_ID";

	/** Set HR_EmployeeReviewer_ID	  */
	public void setHR_EmployeeReviewer_ID (int HR_EmployeeReviewer_ID);

	/** Get HR_EmployeeReviewer_ID	  */
	public int getHR_EmployeeReviewer_ID();

	public org.eevolution.model.I_HR_Employee getHR_EmployeeReviewer() throws RuntimeException;

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws RuntimeException;

    /** Column name HR_Job_ID */
    public static final String COLUMNNAME_HR_Job_ID = "HR_Job_ID";

	/** Set Payroll Job	  */
	public void setHR_Job_ID (int HR_Job_ID);

	/** Get Payroll Job	  */
	public int getHR_Job_ID();

	public org.eevolution.model.I_HR_Job getHR_Job() throws RuntimeException;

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

    /** Column name IncrementAmount */
    public static final String COLUMNNAME_IncrementAmount = "IncrementAmount";

	/** Set IncrementAmount	  */
	public void setIncrementAmount (BigDecimal IncrementAmount);

	/** Get IncrementAmount	  */
	public BigDecimal getIncrementAmount();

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

    /** Column name IsAgree */
    public static final String COLUMNNAME_IsAgree = "IsAgree";

	/** Set IsAgree	  */
	public void setIsAgree (String IsAgree);

	/** Get IsAgree	  */
	public String getIsAgree();

    /** Column name IsAgree_1 */
    public static final String COLUMNNAME_IsAgree_1 = "IsAgree_1";

	/** Set IsAgree_1	  */
	public void setIsAgree_1 (String IsAgree_1);

	/** Get IsAgree_1	  */
	public String getIsAgree_1();

    /** Column name IsDistribute */
    public static final String COLUMNNAME_IsDistribute = "IsDistribute";

	/** Set IsDistribute	  */
	public void setIsDistribute (boolean IsDistribute);

	/** Get IsDistribute	  */
	public boolean isDistribute();

    /** Column name IsDistributeReviewer */
    public static final String COLUMNNAME_IsDistributeReviewer = "IsDistributeReviewer";

	/** Set IsDistributeReviewer	  */
	public void setIsDistributeReviewer (boolean IsDistributeReviewer);

	/** Get IsDistributeReviewer	  */
	public boolean isDistributeReviewer();

    /** Column name Name */
    public static final String COLUMNNAME_Name = "Name";

	/** Set Name.
	  * Alphanumeric identifier of the entity
	  */
	public void setName (String Name);

	/** Get Name.
	  * Alphanumeric identifier of the entity
	  */
	public String getName();

    /** Column name Position */
    public static final String COLUMNNAME_Position = "Position";

	/** Set Position	  */
	public void setPosition (String Position);

	/** Get Position	  */
	public String getPosition();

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

    /** Column name Score */
    public static final String COLUMNNAME_Score = "Score";

	/** Set Score	  */
	public void setScore (BigDecimal Score);

	/** Get Score	  */
	public BigDecimal getScore();

    /** Column name Score_1 */
    public static final String COLUMNNAME_Score_1 = "Score_1";

	/** Set Score_1	  */
	public void setScore_1 (BigDecimal Score_1);

	/** Get Score_1	  */
	public BigDecimal getScore_1();

    /** Column name StartDate */
    public static final String COLUMNNAME_StartDate = "StartDate";

	/** Set Start Date.
	  * First effective day (inclusive)
	  */
	public void setStartDate (Timestamp StartDate);

	/** Get Start Date.
	  * First effective day (inclusive)
	  */
	public Timestamp getStartDate();

    /** Column name StartPoint */
    public static final String COLUMNNAME_StartPoint = "StartPoint";

	/** Set Start Point.
	  * Start point of the gradient colors
	  */
	public void setStartPoint (String StartPoint);

	/** Get Start Point.
	  * Start point of the gradient colors
	  */
	public String getStartPoint();

    /** Column name T_KPIEmployee_ID */
    public static final String COLUMNNAME_T_KPIEmployee_ID = "T_KPIEmployee_ID";

	/** Set T_KPIEmployee	  */
	public void setT_KPIEmployee_ID (int T_KPIEmployee_ID);

	/** Get T_KPIEmployee	  */
	public int getT_KPIEmployee_ID();

    /** Column name T_KPIEmployee_UU */
    public static final String COLUMNNAME_T_KPIEmployee_UU = "T_KPIEmployee_UU";

	/** Set T_KPIEmployee_UU	  */
	public void setT_KPIEmployee_UU (String T_KPIEmployee_UU);

	/** Get T_KPIEmployee_UU	  */
	public String getT_KPIEmployee_UU();

    /** Column name TotalWeight */
    public static final String COLUMNNAME_TotalWeight = "TotalWeight";

	/** Set TotalWeight	  */
	public void setTotalWeight (BigDecimal TotalWeight);

	/** Get TotalWeight	  */
	public BigDecimal getTotalWeight();

    /** Column name TrainingNo1 */
    public static final String COLUMNNAME_TrainingNo1 = "TrainingNo1";

	/** Set TrainingNo1	  */
	public void setTrainingNo1 (String TrainingNo1);

	/** Get TrainingNo1	  */
	public String getTrainingNo1();

    /** Column name TrainingNo2 */
    public static final String COLUMNNAME_TrainingNo2 = "TrainingNo2";

	/** Set TrainingNo2	  */
	public void setTrainingNo2 (String TrainingNo2);

	/** Get TrainingNo2	  */
	public String getTrainingNo2();

    /** Column name TrainingNo3 */
    public static final String COLUMNNAME_TrainingNo3 = "TrainingNo3";

	/** Set TrainingNo3	  */
	public void setTrainingNo3 (String TrainingNo3);

	/** Get TrainingNo3	  */
	public String getTrainingNo3();

    /** Column name TrainingNo4 */
    public static final String COLUMNNAME_TrainingNo4 = "TrainingNo4";

	/** Set TrainingNo4	  */
	public void setTrainingNo4 (String TrainingNo4);

	/** Get TrainingNo4	  */
	public String getTrainingNo4();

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

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();

    /** Column name manualscore */
    public static final String COLUMNNAME_manualscore = "manualscore";

	/** Set manualscore	  */
	public void setmanualscore (BigDecimal manualscore);

	/** Get manualscore	  */
	public BigDecimal getmanualscore();

    /** Column name proposedDesig_ID */
    public static final String COLUMNNAME_proposedDesig_ID = "proposedDesig_ID";

	/** Set proposedDesig_ID	  */
	public void setproposedDesig_ID (int proposedDesig_ID);

	/** Get proposedDesig_ID	  */
	public int getproposedDesig_ID();

    /** Column name remarks */
    public static final String COLUMNNAME_remarks = "remarks";

	/** Set remarks	  */
	public void setremarks (String remarks);

	/** Get remarks	  */
	public String getremarks();

    /** Column name supervisorcomments */
    public static final String COLUMNNAME_supervisorcomments = "supervisorcomments";

	/** Set supervisorcomments	  */
	public void setsupervisorcomments (String supervisorcomments);

	/** Get supervisorcomments	  */
	public String getsupervisorcomments();
}
