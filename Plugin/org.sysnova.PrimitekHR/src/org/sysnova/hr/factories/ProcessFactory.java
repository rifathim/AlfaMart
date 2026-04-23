/***********************************************************************
 * This file is part of iDempiere ERP Open Source                      *
 * http://www.idempiere.org                                            *
 *                                                                     *
 * Copyright (C) Contributors                                          *
 *                                                                     *
 * This program is free software; you can redistribute it and/or       *
 * modify it under the terms of the GNU General Public License         *
 * as published by the Free Software Foundation; either version 2      *
 * of the License, or (at your option) any later version.              *
 *                                                                     *
 * This program is distributed in the hope that it will be useful,     *
 * but WITHOUT ANY WARRANTY; without even the implied warranty of      *
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the        *
 * GNU General Public License for more details.                        *
 *                                                                     *
 * You should have received a copy of the GNU General Public License   *
 * along with this program; if not, write to the Free Software         *
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston,          *
 * MA 02110-1301, USA.                                                 *
 *                                                                     *
 * Contributors:                                                       *
 * - hengsin                         								   *
 **********************************************************************/
package org.sysnova.hr.factories;

import org.adempiere.base.IProcessFactory;
import org.compiere.process.ProcessCall;
import org.sysnova.hr.process.GetAttendance;
import org.sysnova.hr.process.GetAttendanceFromAccess;
import org.sysnova.hr.process.HRCreateAttendance;
import org.sysnova.hr.process.HRCreateMonthlyAttendance;
import org.sysnova.hr.process.HRCreatePayrollProcess;
import org.sysnova.hr.process.HRCreatePeriods;
import org.sysnova.hr.process.HRHistoryProcessing;
 import org.sysnova.hr.process.PayrollProcessing;

public class ProcessFactory implements IProcessFactory {
	@Override
	public ProcessCall newProcessInstance(String className) {
		if(className.equals("org.sysnova.hr.process.GetAttendance"))
		{
			return new GetAttendance();
		}
		if(className.equals("org.sysnova.hr.process.HRCreatePayrollProcess"))
		{
			return new HRCreatePayrollProcess();
		}
		if(className.equals("org.sysnova.hr.process.HRCreatePeriods"))
		{
			return new HRCreatePeriods();
		}
		//
		if(className.equals("org.sysnova.hr.process.HRHistoryProcessing"))
		{
			return new HRHistoryProcessing();
		}
		if(className.equals("org.sysnova.hr.process.PayrollProcessing"))
		{
			return new PayrollProcessing();
		}
		if(className.equals("org.sysnova.hr.process.GetAttendanceFromAccess"))
		{
			return new GetAttendanceFromAccess();
		}
		if(className.equals("org.sysnova.hr.process.HRCreateAttendance"))
		{
			return new HRCreateAttendance();
		}
		if(className.equals("org.sysnova.hr.process.HRCreateMonthlyAttendance"))
		{
			return new HRCreateMonthlyAttendance();
		}
		
		
		return null;
	}

}
