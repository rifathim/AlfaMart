/**********************************************************************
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
* - Carlos Ruiz - globalqss                                           *
**********************************************************************/

package org.sysnova.factories;

import org.adempiere.base.IProcessFactory;
import org.compiere.process.ProcessCall;
import org.sysnova.process.PrintReportADJ;
import org.sysnova.process.PrintReportIU;
import org.sysnova.process.PrintReportInvoice;
import org.sysnova.process.PrintReportMove;
import org.sysnova.process.PrintReportVDS;
import org.sysnova.process.ProcessCompleteSDAdjustment;
import org.sysnova.process.Process_Return_Data;
import org.sysnova.process.Process_VDS;

public class ProcessFactory implements IProcessFactory {

	@Override
	public ProcessCall newProcessInstance(String className) {
		ProcessCall process = null;
		if ("org.sysnova.process.Process_VDS".equals(className)) {
			try {
				process =  Process_VDS.class.getConstructor().newInstance();
			} catch (Exception e) {}
		} 
		if ("org.sysnova.process.Process_Return_Data".equals(className)) {
			try {
				process =  Process_Return_Data.class.getConstructor().newInstance();
			} catch (Exception e) {}
		} 
		if ("org.sysnova.process.ProcessCompleteSDAdjustment".equals(className)) {
			try {
				process =  ProcessCompleteSDAdjustment.class.getConstructor().newInstance();
			} catch (Exception e) {}
		} 
		if ("org.sysnova.process.PrintReportInvoice".equals(className)) {
			try {
				process =  PrintReportInvoice.class.getConstructor().newInstance();
			} catch (Exception e) {}
		}
		if ("org.sysnova.process.PrintReportIU".equals(className)) {
			try {
				process =  PrintReportIU.class.getConstructor().newInstance();
			} catch (Exception e) {}
		}
		if ("org.sysnova.process.PrintReportMove".equals(className)) {
			try {
				process =  PrintReportMove.class.getConstructor().newInstance();
			} catch (Exception e) {}
		}
		if ("org.sysnova.process.PrintReportVDS".equals(className)) {
			try {
				process =  PrintReportVDS.class.getConstructor().newInstance();
			} catch (Exception e) {}
		}
		if ("org.sysnova.process.PrintReportADJ".equals(className)) {
			try {
				process =  PrintReportADJ.class.getConstructor().newInstance();
			} catch (Exception e) {}
		}
		return process;
	}

}
