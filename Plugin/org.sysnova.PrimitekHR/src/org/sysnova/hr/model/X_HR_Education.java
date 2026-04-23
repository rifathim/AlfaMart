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

/** Generated Model for HR_Education
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="HR_Education")
public class X_HR_Education extends PO implements I_HR_Education, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250721L;

    /** Standard Constructor */
    public X_HR_Education (Properties ctx, int HR_Education_ID, String trxName)
    {
      super (ctx, HR_Education_ID, trxName);
      /** if (HR_Education_ID == 0)
        {
			setC_BPartner_ID (0);
			setHR_Education_ID (0);
			setIsVerified (false);
// N
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_HR_Education (Properties ctx, int HR_Education_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, HR_Education_ID, trxName, virtualColumns);
      /** if (HR_Education_ID == 0)
        {
			setC_BPartner_ID (0);
			setHR_Education_ID (0);
			setIsVerified (false);
// N
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_HR_Education (Properties ctx, String HR_Education_UU, String trxName)
    {
      super (ctx, HR_Education_UU, trxName);
      /** if (HR_Education_UU == null)
        {
			setC_BPartner_ID (0);
			setHR_Education_ID (0);
			setIsVerified (false);
// N
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_HR_Education (Properties ctx, String HR_Education_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, HR_Education_UU, trxName, virtualColumns);
      /** if (HR_Education_UU == null)
        {
			setC_BPartner_ID (0);
			setHR_Education_ID (0);
			setIsVerified (false);
// N
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_HR_Education (Properties ctx, ResultSet rs, String trxName)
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
      StringBuilder sb = new StringBuilder ("X_HR_Education[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Board/University.
		@param BoardorUniversity Board/University
	*/
	public void setBoardorUniversity (String BoardorUniversity)
	{
		set_Value (COLUMNNAME_BoardorUniversity, BoardorUniversity);
	}

	/** Get Board/University.
		@return Board/University	  */
	public String getBoardorUniversity()
	{
		return (String)get_Value(COLUMNNAME_BoardorUniversity);
	}

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException
	{
		return (org.compiere.model.I_C_BPartner)MTable.get(getCtx(), org.compiere.model.I_C_BPartner.Table_ID)
			.getPO(getC_BPartner_ID(), get_TrxName());
	}

	/** Set Business Partner.
		@param C_BPartner_ID Identifies a Business Partner
	*/
	public void setC_BPartner_ID (int C_BPartner_ID)
	{
		if (C_BPartner_ID < 1)
			set_Value (COLUMNNAME_C_BPartner_ID, null);
		else
			set_Value (COLUMNNAME_C_BPartner_ID, Integer.valueOf(C_BPartner_ID));
	}

	/** Get Business Partner.
		@return Identifies a Business Partner
	  */
	public int getC_BPartner_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_C_BPartner_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** First Class = F */
	public static final String CLASSORGRADE_FirstClass = "F";
	/** Grade = G */
	public static final String CLASSORGRADE_Grade = "G";
	/** Second Class = S */
	public static final String CLASSORGRADE_SecondClass = "S";
	/** Third Class = T */
	public static final String CLASSORGRADE_ThirdClass = "T";
	/** Set ClassOrGrade.
		@param ClassOrGrade ClassOrGrade
	*/
	public void setClassOrGrade (String ClassOrGrade)
	{

		set_Value (COLUMNNAME_ClassOrGrade, ClassOrGrade);
	}

	/** Get ClassOrGrade.
		@return ClassOrGrade	  */
	public String getClassOrGrade()
	{
		return (String)get_Value(COLUMNNAME_ClassOrGrade);
	}

	/** Set DegreeName.
		@param DegreeName DegreeName
	*/
	public void setDegreeName (String DegreeName)
	{
		set_Value (COLUMNNAME_DegreeName, DegreeName);
	}

	/** Get DegreeName.
		@return DegreeName	  */
	public String getDegreeName()
	{
		return (String)get_Value(COLUMNNAME_DegreeName);
	}

	/** Arts = A */
	public static final String EDUCATIONGROUP_Arts = "A";
	/** Commerce = C */
	public static final String EDUCATIONGROUP_Commerce = "C";
	/** Science = S */
	public static final String EDUCATIONGROUP_Science = "S";
	/** Set EducationGroup.
		@param EducationGroup EducationGroup
	*/
	public void setEducationGroup (String EducationGroup)
	{

		set_Value (COLUMNNAME_EducationGroup, EducationGroup);
	}

	/** Get EducationGroup.
		@return EducationGroup	  */
	public String getEducationGroup()
	{
		return (String)get_Value(COLUMNNAME_EducationGroup);
	}

	/** No Education = 01 */
	public static final String EDUCATION_LEVEL_NoEducation = "01";
	/** Under S.S.C = 02 */
	public static final String EDUCATION_LEVEL_UnderSSC = "02";
	/** SSC or Equivalent = 03 */
	public static final String EDUCATION_LEVEL_SSCOrEquivalent = "03";
	/** HSC or Equivalent = 04 */
	public static final String EDUCATION_LEVEL_HSCOrEquivalent = "04";
	/** Graduate = 05 */
	public static final String EDUCATION_LEVEL_Graduate = "05";
	/** Postgraduate = 06 */
	public static final String EDUCATION_LEVEL_Postgraduate = "06";
	/** Professional Degree = 07 */
	public static final String EDUCATION_LEVEL_ProfessionalDegree = "07";
	/** Set Education_Level.
		@param Education_Level Education_Level
	*/
	public void setEducation_Level (String Education_Level)
	{

		set_Value (COLUMNNAME_Education_Level, Education_Level);
	}

	/** Get Education_Level.
		@return Education_Level	  */
	public String getEducation_Level()
	{
		return (String)get_Value(COLUMNNAME_Education_Level);
	}

	/** Set Educational_Institute_Name.
		@param Educational_Institute_Name Educational_Institute_Name
	*/
	public void setEducational_Institute_Name (String Educational_Institute_Name)
	{
		set_Value (COLUMNNAME_Educational_Institute_Name, Educational_Institute_Name);
	}

	/** Get Educational_Institute_Name.
		@return Educational_Institute_Name	  */
	public String getEducational_Institute_Name()
	{
		return (String)get_Value(COLUMNNAME_Educational_Institute_Name);
	}

	/** Set HR_Education.
		@param HR_Education_ID HR_Education
	*/
	public void setHR_Education_ID (int HR_Education_ID)
	{
		if (HR_Education_ID < 1)
			set_ValueNoCheck (COLUMNNAME_HR_Education_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_HR_Education_ID, Integer.valueOf(HR_Education_ID));
	}

	/** Get HR_Education.
		@return HR_Education	  */
	public int getHR_Education_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Education_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set HR_Education_UU.
		@param HR_Education_UU HR_Education_UU
	*/
	public void setHR_Education_UU (String HR_Education_UU)
	{
		set_Value (COLUMNNAME_HR_Education_UU, HR_Education_UU);
	}

	/** Get HR_Education_UU.
		@return HR_Education_UU	  */
	public String getHR_Education_UU()
	{
		return (String)get_Value(COLUMNNAME_HR_Education_UU);
	}

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws RuntimeException
	{
		return (org.eevolution.model.I_HR_Employee)MTable.get(getCtx(), org.eevolution.model.I_HR_Employee.Table_ID)
			.getPO(getHR_Employee_ID(), get_TrxName());
	}

	/** Set Payroll Employee.
		@param HR_Employee_ID Payroll Employee
	*/
	public void setHR_Employee_ID (int HR_Employee_ID)
	{
		if (HR_Employee_ID < 1)
			set_Value (COLUMNNAME_HR_Employee_ID, null);
		else
			set_Value (COLUMNNAME_HR_Employee_ID, Integer.valueOf(HR_Employee_ID));
	}

	/** Get Payroll Employee.
		@return Payroll Employee	  */
	public int getHR_Employee_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_HR_Employee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set Verified.
		@param IsVerified The BOM configuration has been verified
	*/
	public void setIsVerified (boolean IsVerified)
	{
		set_ValueNoCheck (COLUMNNAME_IsVerified, Boolean.valueOf(IsVerified));
	}

	/** Get Verified.
		@return The BOM configuration has been verified
	  */
	public boolean isVerified()
	{
		Object oo = get_Value(COLUMNNAME_IsVerified);
		if (oo != null)
		{
			 if (oo instanceof Boolean)
				 return ((Boolean)oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/** Set MajorSubject.
		@param MajorSubject MajorSubject
	*/
	public void setMajorSubject (String MajorSubject)
	{
		set_Value (COLUMNNAME_MajorSubject, MajorSubject);
	}

	/** Get MajorSubject.
		@return MajorSubject	  */
	public String getMajorSubject()
	{
		return (String)get_Value(COLUMNNAME_MajorSubject);
	}

	/** Set Mark_CGPA_Obtained.
		@param Mark_CGPA_Obtained Mark_CGPA_Obtained
	*/
	public void setMark_CGPA_Obtained (BigDecimal Mark_CGPA_Obtained)
	{
		set_Value (COLUMNNAME_Mark_CGPA_Obtained, Mark_CGPA_Obtained);
	}

	/** Get Mark_CGPA_Obtained.
		@return Mark_CGPA_Obtained	  */
	public BigDecimal getMark_CGPA_Obtained()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Mark_CGPA_Obtained);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Mark_CGPA_Scale.
		@param Mark_CGPA_Scale Mark_CGPA_Scale
	*/
	public void setMark_CGPA_Scale (BigDecimal Mark_CGPA_Scale)
	{
		set_Value (COLUMNNAME_Mark_CGPA_Scale, Mark_CGPA_Scale);
	}

	/** Get Mark_CGPA_Scale.
		@return Mark_CGPA_Scale	  */
	public BigDecimal getMark_CGPA_Scale()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_Mark_CGPA_Scale);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}

	/** Set Professional Degree.
		@param ProfessionalDegree Professional Degree
	*/
	public void setProfessionalDegree (String ProfessionalDegree)
	{
		set_Value (COLUMNNAME_ProfessionalDegree, ProfessionalDegree);
	}

	/** Get Professional Degree.
		@return Professional Degree	  */
	public String getProfessionalDegree()
	{
		return (String)get_Value(COLUMNNAME_ProfessionalDegree);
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

	/** Set YearOfPassing.
		@param YearOfPassing YearOfPassing
	*/
	public void setYearOfPassing (Timestamp YearOfPassing)
	{
		set_Value (COLUMNNAME_YearOfPassing, YearOfPassing);
	}

	/** Get YearOfPassing.
		@return YearOfPassing	  */
	public Timestamp getYearOfPassing()
	{
		return (Timestamp)get_Value(COLUMNNAME_YearOfPassing);
	}
}