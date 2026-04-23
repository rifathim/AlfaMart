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
import org.compiere.model.MInventory;
import org.compiere.model.PO;
import org.compiere.util.Env;
import org.sysnova.model.MCostDetailExt;
import org.sysnova.model.MIOC;
import org.sysnova.model.MIOCLine;
import org.sysnova.model.MInventoryExt;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.MInvoiceTaxExt;
import org.sysnova.model.MMovementLineExt;
import org.sysnova.model.MPaymentInovice;
import org.sysnova.model.MPaymentInoviceLine;
import org.sysnova.model.MProductExt;
import org.sysnova.model.MProductionExt;
import org.sysnova.model.MVDSLine;

public class ModelFactory implements IModelFactory {

	@Override
	public Class<?> getClass(String tableName) {
		if (MProductionExt.Table_Name.equals(tableName))
			return MProductionExt.class;
		if (MInventoryExt.Table_Name.equals(tableName))
			return MInventoryExt.class;				
		if (MIOC.Table_Name.equals(tableName))
			return MIOC.class;
		if (MIOCLine.Table_Name.equals(tableName))
			return MIOCLine.class;
		if (MPaymentInovice.Table_Name.equals(tableName))
			return MPaymentInovice.class;
		if (MPaymentInoviceLine.Table_Name.equals(tableName))
			return MPaymentInoviceLine.class;
		if (MMovementLineExt.Table_Name.equals(tableName))
			return MMovementLineExt.class;
		if (MInventoryLineExt.Table_Name.equals(tableName))
			return MInventoryLineExt.class;
		if (MVDSLine.Table_Name.equals(tableName))
			return MVDSLine.class;
		if (MCostDetailExt.Table_Name.equals(tableName))
			return MCostDetailExt.class;
		if (MInvoiceLineExt.Table_Name.equals(tableName))
			return MInvoiceLineExt.class;
		if (MInvoiceTaxExt.Table_Name.equals(tableName))
			return MInvoiceTaxExt.class;
		return null;
	}

	@Override
	public PO getPO(String tableName, int Record_ID, String trxName) {
		if (MProductionExt.Table_Name.equals(tableName))
			return new MProductionExt(Env.getCtx(), Record_ID, trxName);
		if (MInventoryExt.Table_Name.equals(tableName))
			return new MInventoryExt(Env.getCtx(), Record_ID, trxName);
		if (MIOC.Table_Name.equals(tableName))
			return new MIOC(Env.getCtx(), Record_ID, trxName);
		if (MIOCLine.Table_Name.equals(tableName))
			return new MIOCLine(Env.getCtx(), Record_ID, trxName);		
		if (MPaymentInovice.Table_Name.equals(tableName))
			return new MPaymentInovice(Env.getCtx(), Record_ID, trxName);		
		if (MPaymentInoviceLine.Table_Name.equals(tableName))
			return new MPaymentInoviceLine(Env.getCtx(), Record_ID, trxName);
		//MMovementLineExt
		if (MMovementLineExt.Table_Name.equals(tableName))
			return new MMovementLineExt(Env.getCtx(), Record_ID, trxName);
		//MInventoryLineExt
		if (MInventoryLineExt.Table_Name.equals(tableName))
			return new MInventoryLineExt(Env.getCtx(), Record_ID, trxName);
		//MVDSLine
		if (MVDSLine.Table_Name.equals(tableName))
			return new MVDSLine(Env.getCtx(), Record_ID, trxName);
		if (MCostDetailExt.Table_Name.equals(tableName))
			return new MCostDetailExt(Env.getCtx(), Record_ID, trxName);
		if (MInvoiceLineExt.Table_Name.equals(tableName))
			return new MInvoiceLineExt(Env.getCtx(), Record_ID, trxName);
		if (MInvoiceTaxExt.Table_Name.equals(tableName))
			return new MInvoiceTaxExt(Env.getCtx(), Record_ID, trxName);
		
		
		return null;
	}

	@Override
	public PO getPO(String tableName, ResultSet rs, String trxName) {
		if (MProductionExt.Table_Name.equals(tableName))
			return new MProductionExt(Env.getCtx(), rs, trxName);
		if (MInventoryExt.Table_Name.equals(tableName))
			return new MInventoryExt(Env.getCtx(), rs, trxName);
		if (MIOC.Table_Name.equals(tableName))
			return new MIOC(Env.getCtx(), rs, trxName);
		if (MIOCLine.Table_Name.equals(tableName))
			return new MIOCLine(Env.getCtx(), rs, trxName);
		//MPaymentInovice
		if (MPaymentInovice.Table_Name.equals(tableName))
			return new MPaymentInovice(Env.getCtx(), rs, trxName);
		//MPaymentInoviceLine
		if (MPaymentInoviceLine.Table_Name.equals(tableName))
			return new MPaymentInoviceLine(Env.getCtx(), rs, trxName);
		//MMovementLineExt
		if (MMovementLineExt.Table_Name.equals(tableName))
			return new MMovementLineExt(Env.getCtx(), rs, trxName);
		//MInventoryLineExt
		if (MInventoryLineExt.Table_Name.equals(tableName))
			return new MInventoryLineExt(Env.getCtx(), rs, trxName);
		//MVDSLine
		if (MVDSLine.Table_Name.equals(tableName))
			return new MVDSLine(Env.getCtx(), rs, trxName);
		if (MCostDetailExt.Table_Name.equals(tableName))
			return new MCostDetailExt(Env.getCtx(), rs, trxName);
		if (MInvoiceLineExt.Table_Name.equals(tableName))
			return new MInvoiceLineExt(Env.getCtx(), rs, trxName);
		if (MInvoiceTaxExt.Table_Name.equals(tableName))
			return new MInvoiceTaxExt(Env.getCtx(), rs, trxName);
		
		return null;
	}

}
