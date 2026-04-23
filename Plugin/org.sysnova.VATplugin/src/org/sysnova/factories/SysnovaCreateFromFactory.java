package org.sysnova.factories;

import org.compiere.grid.ICreateFrom;
import org.compiere.grid.ICreateFromFactory;
import org.compiere.model.GridTab;
import org.compiere.model.I_C_Order;
import org.compiere.model.I_M_Inventory;
import org.compiere.model.I_C_Invoice;
import org.sysnova.webui.apps.form.WCreateFromInvoiceToDisposalUI;
import org.sysnova.webui.apps.form.WCreateFromNoteInvoiceToInvoiceLine;

/**
 * 
 * @author Fabian Aguilar faaguilar@gmail.com
 *
 */
public class SysnovaCreateFromFactory implements ICreateFromFactory {
	@Override
	public ICreateFrom create(GridTab mTab) 
	{
		String tableName = mTab.getTableName();
		if (tableName.equals(I_M_Inventory.Table_Name))
			return new WCreateFromInvoiceToDisposalUI(mTab);
		//2024-12-12 added by shanzida
		if (tableName.equals(I_C_Invoice.Table_Name))
			return new WCreateFromNoteInvoiceToInvoiceLine(mTab);
		
		return null;
	}
}
