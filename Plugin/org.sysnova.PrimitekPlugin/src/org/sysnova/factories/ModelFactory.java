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

import java.sql.ResultSet;

import org.adempiere.base.IModelFactory;
import org.compiere.model.MRfQ;
import org.compiere.model.MRfQLineQty;
import org.compiere.model.PO;
import org.compiere.util.Env;
import org.sysnova.model.MAnalysis;
import org.sysnova.model.MAnalysisLine;
import org.sysnova.model.MInLine;
import org.sysnova.model.MInOutExt;
import org.sysnova.general.model.MInvoiceExt;
import org.sysnova.general.model.MInvoiceLineExt;
import org.sysnova.model.MLabTest;
import org.sysnova.general.model.MMovementExt;
import org.sysnova.general.model.MOrderExt;
import org.sysnova.general.model.MOrderLineExt;
import org.sysnova.model.MProformaInvoice;
import org.sysnova.model.MProformaInvoiceLine;
import org.sysnova.model.MReceiving;
import org.sysnova.model.MRequisitionLineExt;
import org.sysnova.model.MRfQExt;
import org.sysnova.model.MRfQLineQtyExt;
import org.sysnova.model.MSampleRegistration;
import org.sysnova.model.MSupplier;
import org.sysnova.model.MlabTestLine;
import org.sysnova.model.X_LT_Retest;
import org.sysnova.model.X_LT_Retest_History;


public class ModelFactory implements IModelFactory {

	@Override
	public Class<?> getClass(String tableName) {
		if (MRfQ.Table_Name.equals(tableName))
			return MRfQExt.class;
		if (MProformaInvoice.Table_Name.equals(tableName))
			return MProformaInvoice.class;
		if(tableName.equalsIgnoreCase(MAnalysis.Table_Name))
			return MAnalysis.class;
		if(tableName.equalsIgnoreCase(MAnalysisLine.Table_Name))
			return MAnalysisLine.class;
		if(tableName.equalsIgnoreCase(MInLine.Table_Name))
			return MInLine.class;
		if(tableName.equalsIgnoreCase(MLabTest.Table_Name))
			return MLabTest.class;
		if(tableName.equalsIgnoreCase(MlabTestLine.Table_Name))
			return MlabTestLine.class;
		if(tableName.equalsIgnoreCase(MReceiving.Table_Name))
			return MReceiving.class;
		if(tableName.equalsIgnoreCase(MSampleRegistration.Table_Name))
			return MSampleRegistration.class;
		if(tableName.equalsIgnoreCase(MSupplier.Table_Name))
			return MSupplier.class;
 		if(tableName.equalsIgnoreCase(X_LT_Retest.Table_Name))
			return X_LT_Retest.class;
		if(tableName.equalsIgnoreCase(X_LT_Retest_History.Table_Name))
			return X_LT_Retest_History.class;
		if (MProformaInvoiceLine.Table_Name.equals(tableName))
			return MProformaInvoiceLine.class;
		if (MRfQLineQtyExt.Table_Name.equals(tableName))
			return MRfQLineQtyExt.class;
		if (MMovementExt.Table_Name.equals(tableName))
			return MMovementExt.class;
		
		if (MRequisitionLineExt.Table_Name.equals(tableName))
			return MRequisitionLineExt.class;
		
		if (MInOutExt.Table_Name.equals(tableName))
			return MInOutExt.class;
		
 		return null;
	}

	@Override
	public PO getPO(String tableName, int Record_ID, String trxName) {
		if (MRfQ.Table_Name.equals(tableName))
			return new MRfQExt(Env.getCtx(), Record_ID, trxName);
		if (MProformaInvoice.Table_Name.equals(tableName))
			return new MProformaInvoice(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MAnalysis.Table_Name))
			return new MAnalysis(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MAnalysisLine.Table_Name))
			return new MAnalysisLine(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MInLine.Table_Name))
			return new MInLine(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MLabTest.Table_Name))
			return new MLabTest(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MlabTestLine.Table_Name))
			return new MlabTestLine(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MSampleRegistration.Table_Name))
			return new MSampleRegistration(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MSupplier.Table_Name))
			return new MSupplier(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MReceiving.Table_Name))
			return new MReceiving(Env.getCtx(), Record_ID, trxName);
 		if(tableName.equalsIgnoreCase(X_LT_Retest.Table_Name))
			return new X_LT_Retest(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(X_LT_Retest_History.Table_Name))
			return new X_LT_Retest_History(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MProformaInvoiceLine.Table_Name))
			return new MProformaInvoiceLine(Env.getCtx(), Record_ID, trxName);
		 //MRfQLineQtyExt
		if(tableName.equalsIgnoreCase(MRfQLineQtyExt.Table_Name))
			return new MRfQLineQtyExt(Env.getCtx(), Record_ID, trxName);
		
		if(tableName.equalsIgnoreCase(MRequisitionLineExt.Table_Name))
			return new MRequisitionLineExt(Env.getCtx(), Record_ID, trxName);
		if(tableName.equalsIgnoreCase(MMovementExt.Table_Name))
			return new MMovementExt(Env.getCtx(), Record_ID, trxName);
		//MInvoiceLineExt
		
		if(tableName.equalsIgnoreCase(MInOutExt.Table_Name))
			return new MInOutExt(Env.getCtx(), Record_ID, trxName);
			
		return null;
	}

	@Override
	public PO getPO(String tableName, ResultSet rs, String trxName) {
		if (MRfQ.Table_Name.equals(tableName))
			return new MRfQExt(Env.getCtx(), rs, trxName);
		if (MProformaInvoice.Table_Name.equals(tableName))
			return new MProformaInvoice(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MReceiving.Table_Name))
			return new MReceiving(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MSupplier.Table_Name))
			return new MSupplier(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MSampleRegistration.Table_Name))
			return new MSampleRegistration(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MlabTestLine.Table_Name))
			return new MlabTestLine(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MLabTest.Table_Name))
			return new MLabTest(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MInLine.Table_Name))
			return new MInLine(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MAnalysisLine.Table_Name))
			return new MAnalysisLine(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MAnalysis.Table_Name))
			return new MAnalysis(Env.getCtx(), rs, trxName);
 		if(tableName.equalsIgnoreCase(X_LT_Retest.Table_Name))
			return new X_LT_Retest(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(X_LT_Retest_History.Table_Name))
			return new X_LT_Retest_History(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MProformaInvoiceLine.Table_Name))
			return new MProformaInvoiceLine(Env.getCtx(), rs, trxName);
		//MRfQLineQtyExt
		if(tableName.equalsIgnoreCase(MRfQLineQtyExt.Table_Name))
			return new MRfQLineQtyExt(Env.getCtx(), rs, trxName);
		
		if(tableName.equalsIgnoreCase(MRequisitionLineExt.Table_Name))
			return new MRequisitionLineExt(Env.getCtx(), rs, trxName);
		//MInvoiceLineExt
		
		if(tableName.equalsIgnoreCase(MInOutExt.Table_Name))
			return new MInOutExt(Env.getCtx(), rs, trxName);
		if(tableName.equalsIgnoreCase(MMovementExt.Table_Name))
			return new MMovementExt(Env.getCtx(), rs, trxName);
		
		
		
		return null;
	}

}
