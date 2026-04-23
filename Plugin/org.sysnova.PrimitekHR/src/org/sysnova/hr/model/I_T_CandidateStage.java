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

/** Generated Interface for T_CandidateStage
 *  @author iDempiere (generated) 
 *  @version Release 12
 */
@SuppressWarnings("all")
public interface I_T_CandidateStage 
{

    /** TableName=T_CandidateStage */
    public static final String Table_Name = "T_CandidateStage";

    /** AD_Table_ID=1000105 */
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

    /** Column name Amount */
    public static final String COLUMNNAME_Amount = "Amount";

	/** Set Amount.
	  * Amount in a defined currency
	  */
	public void setAmount (BigDecimal Amount);

	/** Get Amount.
	  * Amount in a defined currency
	  */
	public BigDecimal getAmount();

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

    /** Column name DateTrx */
    public static final String COLUMNNAME_DateTrx = "DateTrx";

	/** Set Transaction Date.
	  * Transaction Date
	  */
	public void setDateTrx (Timestamp DateTrx);

	/** Get Transaction Date.
	  * Transaction Date
	  */
	public Timestamp getDateTrx();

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

    /** Column name DurationType */
    public static final String COLUMNNAME_DurationType = "DurationType";

	/** Set Duration Type	  */
	public void setDurationType (String DurationType);

	/** Get Duration Type	  */
	public String getDurationType();

    /** Column name InterviewMode */
    public static final String COLUMNNAME_InterviewMode = "InterviewMode";

	/** Set Interview Mode	  */
	public void setInterviewMode (String InterviewMode);

	/** Get Interview Mode	  */
	public String getInterviewMode();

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

    /** Column name PlannedAmt */
    public static final String COLUMNNAME_PlannedAmt = "PlannedAmt";

	/** Set Planned Amount.
	  * Planned amount for this project
	  */
	public void setPlannedAmt (BigDecimal PlannedAmt);

	/** Get Planned Amount.
	  * Planned amount for this project
	  */
	public BigDecimal getPlannedAmt();

    /** Column name ResultOptions */
    public static final String COLUMNNAME_ResultOptions = "ResultOptions";

	/** Set Result Options	  */
	public void setResultOptions (String ResultOptions);

	/** Get Result Options	  */
	public String getResultOptions();

    /** Column name StageType */
    public static final String COLUMNNAME_StageType = "StageType";

	/** Set Stage Type	  */
	public void setStageType (String StageType);

	/** Get Stage Type	  */
	public String getStageType();

    /** Column name T_CandidateStage_ID */
    public static final String COLUMNNAME_T_CandidateStage_ID = "T_CandidateStage_ID";

	/** Set Candidate  Stage 	  */
	public void setT_CandidateStage_ID (int T_CandidateStage_ID);

	/** Get Candidate  Stage 	  */
	public int getT_CandidateStage_ID();

    /** Column name T_CandidateStage_UU */
    public static final String COLUMNNAME_T_CandidateStage_UU = "T_CandidateStage_UU";

	/** Set T_CandidateStage_UU	  */
	public void setT_CandidateStage_UU (String T_CandidateStage_UU);

	/** Get T_CandidateStage_UU	  */
	public String getT_CandidateStage_UU();

    /** Column name T_HR_InterviewerPool_ID */
    public static final String COLUMNNAME_T_HR_InterviewerPool_ID = "T_HR_InterviewerPool_ID";

	/** Set Interviewer Pool	  */
	public void setT_HR_InterviewerPool_ID (int T_HR_InterviewerPool_ID);

	/** Get Interviewer Pool	  */
	public int getT_HR_InterviewerPool_ID();

 
    /** Column name T_RecruitmentCandidate_ID */
    public static final String COLUMNNAME_T_RecruitmentCandidate_ID = "T_RecruitmentCandidate_ID";

	/** Set Recruitment Candidate	  */
	public void setT_RecruitmentCandidate_ID (int T_RecruitmentCandidate_ID);

	/** Get Recruitment Candidate	  */
	public int getT_RecruitmentCandidate_ID();

	public I_T_RecruitmentCandidate getT_RecruitmentCandidate() throws RuntimeException;

    /** Column name T_RecruitmentStage_ID */
    public static final String COLUMNNAME_T_RecruitmentStage_ID = "T_RecruitmentStage_ID";

	/** Set Recruitment Stage	  */
	public void setT_RecruitmentStage_ID (int T_RecruitmentStage_ID);

	/** Get Recruitment Stage	  */
	public int getT_RecruitmentStage_ID();

 
    /** Column name TimeOutInSeconds */
    public static final String COLUMNNAME_TimeOutInSeconds = "TimeOutInSeconds";

	/** Set Time Out In Seconds	  */
	public void setTimeOutInSeconds (BigDecimal TimeOutInSeconds);

	/** Get Time Out In Seconds	  */
	public BigDecimal getTimeOutInSeconds();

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
}
