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
/** Generated Model - DO NOT CHANGE */
package org.sysnova.hr.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;

/** Generated Model for T_CandidateStage
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_CandidateStage")
public class X_T_CandidateStage extends PO implements I_T_CandidateStage, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250720L;

    /** Standard Constructor */
    public X_T_CandidateStage (Properties ctx, int T_CandidateStage_ID, String trxName)
    {
      super (ctx, T_CandidateStage_ID, trxName);
      /** if (T_CandidateStage_ID == 0)
        {
			setT_CandidateStage_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_CandidateStage (Properties ctx, int T_CandidateStage_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_CandidateStage_ID, trxName, virtualColumns);
      /** if (T_CandidateStage_ID == 0)
        {
			setT_CandidateStage_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_CandidateStage (Properties ctx, String T_CandidateStage_UU, String trxName)
    {
      super (ctx, T_CandidateStage_UU, trxName);
      /** if (T_CandidateStage_UU == null)
        {
			setT_CandidateStage_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_CandidateStage (Properties ctx, String T_CandidateStage_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_CandidateStage_UU, trxName, virtualColumns);
      /** if (T_CandidateStage_UU == null)
        {
			setT_CandidateStage_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_CandidateStage (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 3 - Client - Org
      */
    protected int get_AccessLevel()
    {
      return accessLevel.intValue();
    }

    /** Load Meta Data */
    protected POInfo initPO (Properties ctx)
    {
      POInfo poi = POInfo.getPOInfo (ctx, Table_ID, get_TrxName());
      return poi;
    }

    public String toString()
    {
      StringBuilder sb = new StringBuilder ("X_T_CandidateStage[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Amount.
		@param Amount Amount in a defined currency
	*/
	public void setAmount (BigDecimal Amount)
	{
		set_Value (COLUMNNAME_Amount, Amount);
	}

	/** Get Amount.
		@return Amount in a defined currency
	  */
	public BigDecimal getAmount()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Amount);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Transaction Date.
		@param DateTrx Transaction Date
	*/
	public void setDateTrx (Timestamp DateTrx)
	{
		set_Value (COLUMNNAME_DateTrx, DateTrx);
	}

	/** Get Transaction Date.
		@return Transaction Date
	  */
	public Timestamp getDateTrx()
	{
		return (Timestamp)get_Value(COLUMNNAME_DateTrx);
	}

	/** Set Description.
		@param Description Optional short description of the record
	*/
	public void setDescription (String Description)
	{
		set_Value (COLUMNNAME_Description, Description);
	}

	/** Get Description.
		@return Optional short description of the record
	  */
	public String getDescription()
	{
		return (String)get_Value(COLUMNNAME_Description);
	}

	/** Days = D */
	public static final String DURATIONTYPE_Days = "D";
	/** Hours = H */
	public static final String DURATIONTYPE_Hours = "H";
	/** Minutes = M */
	public static final String DURATIONTYPE_Minutes = "M";
	/** Months = O */
	public static final String DURATIONTYPE_Months = "O";
	/** Weeks = W */
	public static final String DURATIONTYPE_Weeks = "W";
	/** Set Duration Type.
		@param DurationType Duration Type
	*/
	public void setDurationType (String DurationType)
	{

		set_Value (COLUMNNAME_DurationType, DurationType);
	}

	/** Get Duration Type.
		@return Duration Type	  */
	public String getDurationType()
	{
		return (String)get_Value(COLUMNNAME_DurationType);
	}

	/** Offline = C */
	public static final String INTERVIEWMODE_Offline = "C";
	/** Online = O */
	public static final String INTERVIEWMODE_Online = "O";
	/** Set Interview Mode.
		@param InterviewMode Interview Mode
	*/
	public void setInterviewMode (String InterviewMode)
	{

		set_Value (COLUMNNAME_InterviewMode, InterviewMode);
	}

	/** Get Interview Mode.
		@return Interview Mode	  */
	public String getInterviewMode()
	{
		return (String)get_Value(COLUMNNAME_InterviewMode);
	}

	/** Set Planned Amount.
		@param PlannedAmt Planned amount for this project
	*/
	public void setPlannedAmt (BigDecimal PlannedAmt)
	{
		set_Value (COLUMNNAME_PlannedAmt, PlannedAmt);
	}

	/** Get Planned Amount.
		@return Planned amount for this project
	  */
	public BigDecimal getPlannedAmt()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_PlannedAmt);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Fail = Fail */
	public static final String RESULTOPTIONS_Fail = "Fail";
	/** Hold = Hold */
	public static final String RESULTOPTIONS_Hold = "Hold";
	/** Pass = Pass */
	public static final String RESULTOPTIONS_Pass = "Pass";
	/** Set Result Options.
		@param ResultOptions Result Options
	*/
	public void setResultOptions (String ResultOptions)
	{

		set_Value (COLUMNNAME_ResultOptions, ResultOptions);
	}

	/** Get Result Options.
		@return Result Options	  */
	public String getResultOptions()
	{
		return (String)get_Value(COLUMNNAME_ResultOptions);
	}

	/** HR = HR */
	public static final String STAGETYPE_HR = "HR";
	/** Interview = Interview */
	public static final String STAGETYPE_Interview = "Interview";
	/** Technical = Technical */
	public static final String STAGETYPE_Technical = "Technical";
	/** Test = Test */
	public static final String STAGETYPE_Test = "Test";
	/** Set Stage Type.
		@param StageType Stage Type
	*/
	public void setStageType (String StageType)
	{

		set_Value (COLUMNNAME_StageType, StageType);
	}

	/** Get Stage Type.
		@return Stage Type	  */
	public String getStageType()
	{
		return (String)get_Value(COLUMNNAME_StageType);
	}

	/** Set Candidate  Stage .
		@param T_CandidateStage_ID Candidate  Stage 
	*/
	public void setT_CandidateStage_ID (int T_CandidateStage_ID)
	{
		if (T_CandidateStage_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_CandidateStage_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_CandidateStage_ID, Integer.valueOf(T_CandidateStage_ID));
	}

	/** Get Candidate  Stage .
		@return Candidate  Stage 	  */
	public int getT_CandidateStage_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_CandidateStage_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_CandidateStage_UU.
		@param T_CandidateStage_UU T_CandidateStage_UU
	*/
	public void setT_CandidateStage_UU (String T_CandidateStage_UU)
	{
		set_Value (COLUMNNAME_T_CandidateStage_UU, T_CandidateStage_UU);
	}

	/** Get T_CandidateStage_UU.
		@return T_CandidateStage_UU	  */
	public String getT_CandidateStage_UU()
	{
		return (String)get_Value(COLUMNNAME_T_CandidateStage_UU);
	}

 
	/** Set Interviewer Pool.
		@param T_HR_InterviewerPool_ID Interviewer Pool
	*/
	public void setT_HR_InterviewerPool_ID (int T_HR_InterviewerPool_ID)
	{
		if (T_HR_InterviewerPool_ID < 1)
			set_Value (COLUMNNAME_T_HR_InterviewerPool_ID, null);
		else
			set_Value (COLUMNNAME_T_HR_InterviewerPool_ID, Integer.valueOf(T_HR_InterviewerPool_ID));
	}

	/** Get Interviewer Pool.
		@return Interviewer Pool	  */
	public int getT_HR_InterviewerPool_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_InterviewerPool_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	public I_T_RecruitmentCandidate getT_RecruitmentCandidate() throws RuntimeException
	{
		return (I_T_RecruitmentCandidate)MTable.get(getCtx(), I_T_RecruitmentCandidate.Table_ID)
			.getPO(getT_RecruitmentCandidate_ID(), get_TrxName());
	}

	/** Set Recruitment Candidate.
		@param T_RecruitmentCandidate_ID Recruitment Candidate
	*/
	public void setT_RecruitmentCandidate_ID (int T_RecruitmentCandidate_ID)
	{
		if (T_RecruitmentCandidate_ID < 1)
			set_Value (COLUMNNAME_T_RecruitmentCandidate_ID, null);
		else
			set_Value (COLUMNNAME_T_RecruitmentCandidate_ID, Integer.valueOf(T_RecruitmentCandidate_ID));
	}

	/** Get Recruitment Candidate.
		@return Recruitment Candidate	  */
	public int getT_RecruitmentCandidate_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_RecruitmentCandidate_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}
 
	/** Set Recruitment Stage.
		@param T_RecruitmentStage_ID Recruitment Stage
	*/
	public void setT_RecruitmentStage_ID (int T_RecruitmentStage_ID)
	{
		if (T_RecruitmentStage_ID < 1)
			set_Value (COLUMNNAME_T_RecruitmentStage_ID, null);
		else
			set_Value (COLUMNNAME_T_RecruitmentStage_ID, Integer.valueOf(T_RecruitmentStage_ID));
	}

	/** Get Recruitment Stage.
		@return Recruitment Stage	  */
	public int getT_RecruitmentStage_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_RecruitmentStage_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Time Out In Seconds.
		@param TimeOutInSeconds Time Out In Seconds
	*/
	public void setTimeOutInSeconds (BigDecimal TimeOutInSeconds)
	{
		set_Value (COLUMNNAME_TimeOutInSeconds, TimeOutInSeconds);
	}

	/** Get Time Out In Seconds.
		@return Time Out In Seconds	  */
	public BigDecimal getTimeOutInSeconds()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_TimeOutInSeconds);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Search Key.
		@param Value Search key for the record in the format required - must be unique
	*/
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue()
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
}