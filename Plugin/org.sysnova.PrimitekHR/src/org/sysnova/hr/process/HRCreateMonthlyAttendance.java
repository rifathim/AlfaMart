/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * Copyright (C) 2003-2008 e-Evolution,SC. All Rights Reserved.               *
 * Contributor(s): Victor Perez www.e-evolution.com                           *
 *****************************************************************************/
package org.sysnova.hr.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.logging.Level;

import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.sysnova.hr.model.X_HR_Period;
import org.sysnova.hr.model.MHRAttendance;
import org.sysnova.hr.model.MHREmployee;
 
@org.adempiere.base.annotation.Process
public class HRCreateMonthlyAttendance extends SvrProcess
{
	private int p_HR_Period_ID = 0;
	X_HR_Period pd=null;
	int cnt=0;
	Timestamp startdate=null;
	Timestamp enddate=null;

	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (name.equals("HR_Period_ID"))
				p_HR_Period_ID = para[i].getParameterAsInt();
			else
				log.log(Level.SEVERE, "prepare - Unknown Parameter: " + name);
		}
		
		pd=new X_HR_Period(getCtx(), p_HR_Period_ID, get_TrxName());
		startdate=pd.getStartDate();
		enddate=pd.getEndDate();
		
	}	//	prepare


	/**
	 *  Perform process.
	 *  @return Message (translated text)
	 *  @throws Exception if not successful
	 */
	protected String doIt() throws Exception
	{
		cnt = createAttendance();

		return "@OK@."+cnt+" Payroll Attendance Created";
	}	//	doIt

	
	private int createAttendance()
	{
		int created = 0;
		//'CT','PNT' => contactual and Permanent
		String sql = "SELECT DISTINCT AD_Org_ID,HR_Employee_ID FROM HR_Employee WHERE isactive='Y' and AD_Client_ID = "+getAD_Client_ID()+"";
		
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				int orgid = rs.getInt("AD_Org_ID");
				int empid = rs.getInt("HR_Employee_ID");
				MHREmployee emp = new MHREmployee(getCtx(), empid, get_TrxName());
				int user2_id=(int)emp.get_Value("User2_ID");
				String empname = emp.getName();
				String cardno = (String)emp.get_Value("value");
				Timestamp joindate = emp.getStartDate();
				
				String sqlEmpWeekend = ("SELECT count(*) FROM T_HR_Weekend WHERE HR_EMPLOYEE_ID = '"+empid+"' AND isactive='Y'");
				int weekendForEmp = DB.getSQLValue(get_TrxName(),sqlEmpWeekend);
				
				String sqlLocationWeekend = ("SELECT count(*) FROM T_HR_Weekend WHERE HR_EMPLOYEE_ID = '"+user2_id+"' AND isactive='Y'");
				int weekendForLocation = DB.getSQLValue(get_TrxName(),sqlLocationWeekend);
				
				String str="";
				if(weekendForEmp>0)
				{
					str=" HR_Employee_ID= "+empid+" ";
				}
				else if(weekendForLocation>0)
				{
					str=" User2_ID= "+user2_id+" and HR_Employee_ID is null ";
				}
				else
				{
					str=" AD_Org_ID= "+emp.getAD_Org_ID()+" and HR_Employee_ID is null and User2_ID is null ";
				}
				
				
				int attendance_id=0;
				String sqlAttendance = ("SELECT coalesce(HR_Attendance_ID) FROM HR_Attendance WHERE HR_EMPLOYEE_ID = '"+empid+"' AND HR_PERIOD_ID = '"+p_HR_Period_ID+"'");
				attendance_id=DB.getSQLValue(get_TrxName(),sqlAttendance);
				if(attendance_id<0)
					attendance_id=0;
				
				
				
				String sqlclv ="select coalesce(sum(leavetaken),0) as clv from HR_history where leavetype='CLV'  and hr_employee_id="+empid+" and servicedate between '"+pd.getStartDate()+"' and '"+pd.getEndDate()+"'";
				BigDecimal clv=DB.getSQLValueBD(get_TrxName(),sqlclv);
				
				String sqlmlv ="select coalesce(sum(leavetaken),0) as mlv from HR_history where leavetype='MLV'  and hr_employee_id="+empid+" and servicedate between '"+pd.getStartDate()+"' and '"+pd.getEndDate()+"'";
				BigDecimal mlv=DB.getSQLValueBD(get_TrxName(),sqlmlv);
				
				String sqlalv ="select coalesce(sum(leavetaken),0) as alv from HR_history where leavetype='ALV'  and hr_employee_id="+empid+" and servicedate between '"+pd.getStartDate()+"' and '"+pd.getEndDate()+"'";
				BigDecimal alv=DB.getSQLValueBD(get_TrxName(),sqlalv);
				
				String sqlMaternatylv ="select coalesce(sum(leavetaken),0) as mal from HR_history where leavetype='MAL'  and hr_employee_id="+empid+" and servicedate between '"+pd.getStartDate()+"' and '"+pd.getEndDate()+"'";
				BigDecimal maternatylv=DB.getSQLValueBD(get_TrxName(),sqlMaternatylv);
				
				String sqlOtherLvPaid ="select coalesce(sum(leavetaken),0) as olvp from HR_history where leavetype='OLP'  and hr_employee_id="+empid+" and servicedate between '"+pd.getStartDate()+"' and '"+pd.getEndDate()+"'";
				BigDecimal otherLvPaid=DB.getSQLValueBD(get_TrxName(),sqlOtherLvPaid);
				
				String sqlOtherLvUnPaid ="select coalesce(sum(leavetaken),0) as olvup from HR_history where leavetype='OLU'  and hr_employee_id="+empid+" and servicedate between '"+pd.getStartDate()+"' and '"+pd.getEndDate()+"'";
				BigDecimal otherLvUnPaid=DB.getSQLValueBD(get_TrxName(),sqlOtherLvUnPaid);
				
				//when joining date is between the period
				if(joindate.compareTo(startdate)==1)
				{
					startdate=joindate;
				}
				
				///BigDecimal weekend=Env.ZERO;
				//Returns number of Weekend for the employee.
				
				//Returns number of Festival Holiday in the period. 
				String sqlFestivalHoliday ="select sum(qty)\n"
						+ "from t_hr_holiday h\n"
						+ "join t_hr_holidayline hl on(h.t_hr_holiday_id=hl.t_hr_holiday_id)\n"
						+ "where hl.datedoc between '"+startdate+"' and '"+enddate+"' \n";
				BigDecimal festivalHoliday=DB.getSQLValueBD(get_TrxName(),sqlFestivalHoliday);
				if(festivalHoliday==null)
				{
					festivalHoliday=Env.ZERO;
				}
				
				 //Returns number of Friday and Saturday Worked in the period.
				String sqlNoofFriAndSaturdayWorked = "select coalesce(count(day),0) \n"+
						   " from( select to_char(minentry, 'day') as day \n"+
						   " from HR_HOSwSummery \n"+
						   " where trunc(minentry) between '"+startdate+"' and '"+enddate+"' \n"+
						   " and  work_no = '"+cardno+"' \n"+
						   " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%' \n"+
						   " and (to_char(minentry, 'day') ilike '%friday%' or to_char(minentry, 'day') ilike '%saturday%')) as t";
				BigDecimal noofFriAndSaturdayWorked=DB.getSQLValueBD(get_TrxName(),sqlNoofFriAndSaturdayWorked);
				
				
				String sqlPresentDays = (" select count(Distinct trunc(minentry)) from HR_HOSwSummery"+
						   " where   trunc(minentry) "+
						   " between '"+startdate+"'  and '"+enddate+"'"+
						   " and work_no = '"+cardno+"'"+
						   " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'");
					

				BigDecimal presentDays=DB.getSQLValueBD(get_TrxName(),sqlPresentDays);
				
				String sqlHDLP=" select coalesce(sum(point),0) from HR_HOSwSummery"+
						   " where   trunc(minentry) between '"+startdate+"'  and '"+enddate+"'"+
						   " and work_no = '"+cardno+"' and point=0.5";
						BigDecimal HDLP=DB.getSQLValueBD(null, sqlHDLP);
						presentDays=presentDays.subtract(HDLP);
						
						
				BigDecimal presentOnHoliday = presentOnHoliday(cardno);
				festivalHoliday=festivalHoliday.subtract(presentOnHoliday);
				
				BigDecimal weekend = getWeekend(str);
				BigDecimal holidayOnWeekend = holidayOnWeekend(cardno,str);
				BigDecimal presentOnWeekend = presentOnWeekend(cardno, str);
				weekend=weekend.subtract(presentOnWeekend).subtract(holidayOnWeekend);
						
				MHRAttendance att=new MHRAttendance(getCtx(),attendance_id,get_TrxName());
				BigDecimal periodDays=att.getPeriodDays(p_HR_Period_ID);
				BigDecimal unAuthAbsent=periodDays.subtract(clv.add(mlv).add(alv).add(maternatylv).add(otherLvPaid).add(otherLvUnPaid)
							.add(weekend).add(festivalHoliday).add(presentDays));
				
				BigDecimal OT=getOverTimeHours(cardno);
				
				att.setAD_Org_ID(orgid);
				att.setHR_Employee_ID(empid);
				att.setHR_Period_ID(p_HR_Period_ID);
				
				att.setPresent(presentDays);
				att.setWeeklyHoliday(weekend);
				att.setFestivalHoliday(festivalHoliday);
				att.setCasualLeave(clv);
				att.setMedicalLeave(mlv);
				att.setAnnualLeave(alv);
				att.setMaternityLeave(maternatylv);
				att.setOtherLeave1(otherLvPaid);
				att.setOtherLeave2(otherLvUnPaid);
				att.setUnauthorizedAbsent(unAuthAbsent);
				att.set_ValueOfColumn("overtimevalue", OT);
				att.save();
				created++;
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			log.log (Level.SEVERE, sql, e);
		}
		return created;
	}
	
	
	
	private BigDecimal presentOnHoliday(String cardno)
	{
		BigDecimal presentOnHoliday=Env.ZERO;
		String sql="select  count(minentry) as parsentonholiday\n"
				+ "from\n"
				+ "(select distinct trunc(minentry) as minentry \n"
				+ " from HR_HOSwSummery \n"
				+ " where trunc(minentry) between '"+startdate+"'  and '"+enddate+"' \n"
				+ " and work_no = '"+cardno+"' and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'\n"
				+ " ) as p\n"
				+ " join\n"
				+ "(\n"
				+ " select ((generate_series(holidayStartdate, holidayEnddate, '1 day'::interval))::date) as hoiliday\n"
				+ "from\n"
				+ "(\n"
				+ " select datedoc::date as holidayStartdate,(datedoc::date+qty-1)::date holidayEnddate \n"
				+ " from t_hr_holidayline where isactive='Y' and datedoc between '"+startdate+"'::date and '"+enddate+"'::date\n"
				+ ") as hd\n"
				+ ") as h on(minentry=hoiliday)";
		presentOnHoliday=DB.getSQLValueBD(get_TrxName(),sql);
		if (presentOnHoliday==null) presentOnHoliday=Env.ZERO;
			
		
		return presentOnHoliday;
	}
	
	private BigDecimal presentOnWeekend(String cardno, String str)
	{
		BigDecimal presentOnWeekend=Env.ZERO;

		String sql="select  coalesce(count(minentry),0) as workonweekend \n"
				+ "from\n"
				+ "(select distinct trunc(minentry) as minentry \n"
				+ " from HR_HOSwSummery \n"
				+ " where trunc(minentry) between '"+startdate+"'  and '"+enddate+"' \n"
				+ " and work_no = '"+cardno+"' and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'\n"
				+ " ) as p\n"
				+ " join\n"
				+ "(select dat1 \n"
				+ " from\n"
				+ " (\n"
				+ " (Select 1,dat1,dname\n"
				+ " from \n"
				+ " (select to_char(((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date), 'day') as dname,\n"
				+ " ((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date) as dat1\n"
				+ " )as a\n"
				+ " where (trim(a.dname) =((select (case when onsunday='Y' then 'sunday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when onmonday='Y' then 'monday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when ontuesday='Y' then 'tuesday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when onwednesday='Y' then 'wednesday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when onthursday='Y' then 'thursday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname)  =((select (case when onfriday='Y' then 'friday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when onsaturday='Y' then 'saturday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ ")\n"
				+ ") as f\n"
				+ ") as h on(minentry=dat1)";
		presentOnWeekend=DB.getSQLValueBD(get_TrxName(),sql);
		if (presentOnWeekend==null) presentOnWeekend=Env.ZERO;
		
		return presentOnWeekend;
	}
	
	
	
	
	private BigDecimal getWeekend(String str)
	{
		BigDecimal weekend=Env.ZERO;

		String sqlWeeklyHoliday1 ="select sum(wend) as weekend\n"
				+ " from\n"
				+ " (\n"
				+ " (Select 1,coalesce(count(dname),0) as wend\n"
				+ " from \n"
				+ " (select to_char(((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date), 'day') as dname\n"
				+ " )as a\n"
				+ " where (trim(a.dname) =((select (case when onsunday='Y' then 'sunday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when onmonday='Y' then 'monday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when ontuesday='Y' then 'tuesday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when onwednesday='Y' then 'wednesday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when onthursday='Y' then 'thursday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname)  =((select (case when onfriday='Y' then 'friday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when onsaturday='Y' then 'saturday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ ")\n"
				+ ") as f";
		weekend=DB.getSQLValueBD(get_TrxName(),sqlWeeklyHoliday1);
		if (weekend==null) weekend=Env.ZERO;

		return weekend;
	}
	
	private BigDecimal holidayOnWeekend(String cardno,String str)
	{
		BigDecimal holidayonweekend=Env.ZERO;

		String sql="select coalesce(count(hoiliday),0) as holidayonweekend \n"
				+ "from\n"
				+ "(\n"
				+ "(\n"
				+ "select ((generate_series(holidayStartdate, holidayEnddate, '1 day'::interval))::date) as hoiliday\n"
				+ "from\n"
				+ "(\n"
				+ " select datedoc::date as holidayStartdate,(datedoc::date+qty-1)::date holidayEnddate \n"
				+ " from t_hr_holidayline where isactive='Y' and datedoc between '"+startdate+"'::date and '"+enddate+"'::date\n"
				+ ") as p\n"
				+ ")\n"
				+ "except \n"
				+ "(select distinct trunc(minentry) as minentry \n"
				+ " from HR_HOSwSummery \n"
				+ " where trunc(minentry) between '"+startdate+"'  and '"+enddate+"' \n"
				+ " and work_no = '"+cardno+"' and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'\n"
				+ " )\n"
				+ ") as h\n"
				+ "join\n"
				+ "(\n"
				+ "Select dat1\n"
				+ " from\n"
				+ "(\n"
				+ " (\n"
				+ " (Select dat1\n"
				+ " from \n"
				+ " (select to_char(((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date), 'day') as dname,\n"
				+ " ((generate_series('"+startdate+"', '"+enddate+"', '1 day'::interval))::date) as dat1\n"
				+ " )as a\n"
				+ " where (trim(a.dname) =((select (case when onsunday='Y' then 'sunday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when onmonday='Y' then 'monday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when ontuesday='Y' then 'tuesday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when onwednesday='Y' then 'wednesday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when onthursday='Y' then 'thursday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname)  =((select (case when onfriday='Y' then 'friday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ "or\n"
				+ "(trim(a.dname) =((select (case when onsaturday='Y' then 'saturday' else null end)\n"
				+ "from t_hr_weekend where "+str+")))\n"
				+ ")\n"
				+ ") except \n"
				+ "(select distinct trunc(minentry) as minentry \n"
				+ " from HR_HOSwSummery \n"
				+ " where trunc(minentry) between '"+startdate+"'  and '"+enddate+"' \n"
				+ " and work_no = '"+cardno+"' and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'\n"
				+ " )\n"
				+ ")as p\n"
				+ ") as w on(hoiliday=dat1)";
		holidayonweekend=DB.getSQLValueBD(get_TrxName(),sql);
		if (holidayonweekend==null) holidayonweekend=Env.ZERO;
		return holidayonweekend;
	}
	
	private BigDecimal getOverTimeHours(String cardno) {
		
		BigDecimal OTHours=Env.ZERO;
		
		String sqlOT=" select sum(ot) as ot\n"
				+ " from\n"
				+ " (\n"
				+ " select minentry,maxentry,round(case when ot<0 then 0 else ot end) as ot\n"
				+ " from\n"
				+ " (\n"
				+ " select minentry,maxentry,(EXTRACT(HOUR FROM ot)+(EXTRACT(MINUTE FROM ot)/60)+(EXTRACT(SECOND FROM ot)/3600)) as ot\n"
				+ " from\n"
				+ " (\n"
				+ " select distinct minentry,maxentry,minentry::time as mintime,maxentry::time as maxtime,\n"
				+ " e.intime::time as intime ,e.outtime::time as outtime ,\n"
				+ " e.outtime::time-e.intime::time as definedworkduration, \n"
				+ " maxentry::time-minentry::time as actualworkduration,\n"
				+ " (maxentry::time-minentry::time)-(e.outtime::time-e.intime::time) as ot\n"
				+ " from HR_HOSwSummery\n"
				+ " join hr_employee e on(work_no=e.value)\n"
				+ " where trunc(minentry) between '"+startdate+"' and '"+enddate+"'\n"
				+ " and work_no = '"+cardno+"'\n"
				+ " ) as f\n"
				+ " ) as othrs\n"
				+ " ) as oth";
		OTHours=DB.getSQLValueBD(get_TrxName(),sqlOT);
		if (OTHours==null) OTHours=Env.ZERO;
		return OTHours;
	}
}
