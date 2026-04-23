/******************************************************************************
 * Copyright (C) 2009 Low Heng Sin                                            *
 * Copyright (C) 2009 Idalica Corporation                                     *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 *****************************************************************************/
package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.apps.IStatusBar;
import org.compiere.grid.CreateFrom;
import org.compiere.minigrid.IMiniTable;
import org.compiere.model.GridTab;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLocator;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MWarehouse;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.sysnova.model.MInventoryExt;
import org.sysnova.model.MInvoiceLineExt;

/**
 * 
 * @author Fabian Aguilar faaguilar@gmail.com
 *
 */
public abstract class CreateFromInvoiceToDisposal extends CreateFrom
{
	/**
	 *  Protected Constructor
	 *  @param mTab MTab
	 */
	public CreateFromInvoiceToDisposal(GridTab mTab)
	{
		super(mTab);
		if (log.isLoggable(Level.INFO)) log.info(mTab.toString());
	}   //  VCreateFromInvoice

	/**
	 *  Dynamic Init
	 *  @return true if initialized
	 */
	public boolean dynInit() throws Exception
	{
		log.config("");
		setTitle(Msg.getElement(Env.getCtx(), "C_Order_ID", false) + " .. " + Msg.translate(Env.getCtx(), "CreateFrom"));

		return true;
	}   //  dynInit

	/**
	 *  Load Data - Shipment not invoiced
	 * @param M_Locator_ID 
	 *  @param M_InOut_ID InOut
	 */
	private int defaultLocator_ID=0;
	protected Vector<Vector<Object>> getInvoiceData(Object Invoice, Object Org, int M_Locator_ID )
	{
		defaultLocator_ID = M_Locator_ID;
		return getInvoiceData (Invoice,Org);
	}   //  loadShipment


	/**
	 *  Load Data - Shipment not invoiced
	 * @param M_Locator_ID 
	 *  @param M_InOut_ID InOut
	 */
	protected Vector<Vector<Object>> getInvoiceData(Object Invoice, Object Org )
	{
		//
		Vector<Vector<Object>> data = new Vector<Vector<Object>>();
		StringBuilder sql = 
				new StringBuilder("select ci.C_Invoice_ID,ci.DocumentNo,ci.DateAcct,cil.M_Product_ID "
						+ " ,p.Name as ProductName,cil.Description,cil.qtyinvoiced,ci.C_BPartner_ID, bp.Name as BpName"
						+ ", cil.C_InvoiceLine_ID, o.Name as OrgName"); 
				sql.append(" from C_Invoice ci " );
				sql.append(" inner join C_InvoiceLine cil on (cil.C_Invoice_ID=ci.C_Invoice_ID)" );
				sql.append(" inner join AD_Org o on (ci.AD_Org_ID=o.AD_Org_ID)" );
				sql.append(" left outer join M_Product p on (cil.M_Product_ID=p.M_Product_ID)" );
				//sql.append(" left outer join C_Charge c on (rl.C_Charge_ID=c.C_Charge_ID)" );
				sql.append(" left outer join C_BPartner bp on (ci.C_BPartner_ID=bp.C_BPartner_ID)" );
				sql.append(" where ci.docstatus='CO' ");
		
		if(Invoice!=null)
			sql.append(" AND cil.C_Invoice_ID=?");
		if(Org!=null)
			sql.append(" AND cil.AD_Org_ID=?");
				
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			int i=1;
			pstmt = DB.prepareStatement(sql.toString(), null);
			if(Invoice!=null)
				pstmt.setInt(i++, (Integer)Invoice);
			if(Org!=null)
				pstmt.setInt(i++, (Integer)Org);
			
			rs = pstmt.executeQuery();
			while (rs.next())
			{
					
				Vector<Object> line = new Vector<Object>(7);
				line.add(new Boolean(false));           //  0-Selection
				line.add(rs.getString(11)); //1-OrgName
				
				KeyNamePair pp =  new KeyNamePair(rs.getInt(4), rs.getString(5).trim());
				line.add(pp);  //  2-DocumentNo Line iD
				line.add(rs.getTimestamp(3));//  3-DateAcct
				
				if(rs.getString(9)!=null)
				{
					pp = new KeyNamePair(rs.getInt(8), rs.getString(9).trim());
					line.add(pp);	//  4-BPartner
				}
				else
					line.add(null); //  4-BPartner
			
				if( rs.getString(5)!=null)
				{
					pp = new KeyNamePair(rs.getInt(4), rs.getString(5).trim());
					line.add(pp);				// 5-Product
				}
				else
				line.add(null);      // 5-Product
												
				line.add(rs.getBigDecimal(7));//6- Qty	
				line.add(rs.getBigDecimal(7));//7- iuiQty	
				line.add(rs.getString(6));   //  8-description
				line.add(getLocatorKeyNamePair(defaultLocator_ID)); // 9-Locator
				line.add(rs.getInt(10)); // 10 line_ID
				data.add(line);
			}
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return data;
	}   //  loadShipment


	/**
	 *  List number of rows selected
	 */
	public void info(IMiniTable miniTable, IStatusBar statusBar)
	{

	}   //  infoInvoice

	protected void configureMiniTable (IMiniTable miniTable)
	{
		miniTable.setColumnClass(0, Boolean.class, false);      //  0-Selection
		miniTable.setColumnClass(1, String.class, true);        //  1-OrgName
		miniTable.setColumnClass(2, String.class, true);        //  2-DocumentNo
		miniTable.setColumnClass(3, Timestamp.class, true);        //  3-DateRequired
		miniTable.setColumnClass(4, String.class, true);        //  4-BPartner
		miniTable.setColumnClass(5, String.class, true);        //  5-Product
		miniTable.setColumnClass(6, BigDecimal.class, true);        // 6-Qty
		miniTable.setColumnClass(7, BigDecimal.class, false);        // 7-iuiQty
		miniTable.setColumnClass(8, String.class, true);        //  8-Description
		miniTable.setColumnClass(9, String.class, false);  //  Locator
		miniTable.setColumnClass(10, String.class, true);  //  Locator

		//  Table UI
		miniTable.autoSize();
	}

	/**
	 *  Save - Create Invoice Lines
	 *  @return true if saved
	 */
	public boolean save(IMiniTable miniTable, String trxName)
	{
		//  Order
		int M_Inventory_ID = ((Integer)getGridTab().getValue("M_Inventory_ID")).intValue();
		MInventoryExt inventory = new MInventoryExt (Env.getCtx(), M_Inventory_ID, trxName);
		if (log.isLoggable(Level.CONFIG)) log.config(inventory.toString());
		
		String sql = "select c.C_Charge_ID from C_Charge c where c.AD_Client_ID = "+Env.getAD_Client_ID(Env.getCtx())
					+" and c.name ='Inventory Adjustment' ";
		int C_Charge_ID = DB.getSQLValue(trxName, sql);
		
		int M_Locator_ID = defaultLocator_ID;
		if (M_Locator_ID == 0) {
			return false;
		}
		//  Lines
		KeyNamePair pp = null;
		for (int i = 0; i < miniTable.getRowCount(); i++)
		{
			if (((Boolean)miniTable.getValueAt(i, 0)).booleanValue())
			{
				System.out.println(" table "+miniTable.getValueAt(i, 10));
				
				int C_InvoiceLine_ID =  (Integer)miniTable.getValueAt(i, 10);
				MInvoiceLineExt rLine = new MInvoiceLineExt (Env.getCtx(), C_InvoiceLine_ID, trxName);
				
				BigDecimal Qty = (BigDecimal)miniTable.getValueAt(i, 6);   
				BigDecimal iuiQty = (BigDecimal)miniTable.getValueAt(i, 7);  
				
				if(iuiQty.compareTo(Qty) == 1) {
					return false;
				}
				
				pp = (KeyNamePair) miniTable.getValueAt(i, 9); // Locator
				// If a locator is specified on the product, choose that otherwise default locator
				M_Locator_ID = pp!=null && pp.getKey()!=0 ? pp.getKey() : defaultLocator_ID;

				//	Create new inventory Line
				System.out.println(" product "+rLine.getM_Product_ID());
				MInventoryLine inventoryLine = new MInventoryLine (Env.getCtx(),0,trxName);
				inventoryLine.setM_Inventory_ID(M_Inventory_ID);
				inventoryLine.setM_Product_ID(rLine.getM_Product_ID());
				inventoryLine.setAD_Org_ID(rLine.getAD_Org_ID());
				inventoryLine.setC_Charge_ID(C_Charge_ID);		
				inventoryLine.setM_Locator_ID(M_Locator_ID);
				inventoryLine.setQtyInternalUse(iuiQty);
				inventoryLine.saveEx();
								
			}   //   if selected
		}   //  for all rows
		
		return true;
	}   //  saveInvoice

	protected Vector<String> getOISColumnNames()
	{
		//  Header Info
	    Vector<String> columnNames = new Vector<String>(7);
	    columnNames.add(Msg.getMsg(Env.getCtx(), "Select"));
	    columnNames.add(Msg.getElement(Env.getCtx(), "AD_Org_ID"));
	    columnNames.add(Msg.translate(Env.getCtx(), "Documentno"));
	    columnNames.add(Msg.translate(Env.getCtx(), "DateRequired"));
	    columnNames.add(Msg.translate(Env.getCtx(), "C_BPartner_ID"));
	    columnNames.add(Msg.getElement(Env.getCtx(), "M_Product_ID", false));
	    columnNames.add(Msg.getElement(Env.getCtx(), "Qty"));
	    columnNames.add(Msg.getElement(Env.getCtx(), "QtyInternalUse"));
	    columnNames.add(Msg.getElement(Env.getCtx(), "Description", false));
	    columnNames.add(Msg.translate(Env.getCtx(), "M_Locator_ID"));
	    columnNames.add(Msg.translate(Env.getCtx(), "C_InvoiceLine_ID"));
	    
	    return columnNames;
	}
	
	/**
	 * Get KeyNamePair for Locator.
	 * If no locator specified or the specified locator is not valid (e.g. warehouse not match),
	 * a default one will be used.
	 * @param M_Locator_ID
	 * @return KeyNamePair (m_locator_id,value)
	 */
	protected KeyNamePair getLocatorKeyNamePair(int M_Locator_ID)
	{
		MLocator locator = null;
		
		// Load desired Locator
		if (M_Locator_ID > 0)
		{
			locator = MLocator.get(Env.getCtx(), M_Locator_ID);
			// Validate warehouse
			if (locator != null && locator.getM_Warehouse_ID() != getM_Warehouse_ID())
			{
				locator = null;
			}
		}
		
		// Try to get from locator field
		if (locator == null)
		{
			if (defaultLocator_ID > 0)
			{
				locator = MLocator.get(Env.getCtx(), defaultLocator_ID);
			}
		}
		// Try to use default locator from Order Warehouse
		if (locator == null && p_order != null && p_order.getM_Warehouse_ID() == getM_Warehouse_ID())
		{
			MWarehouse wh = MWarehouse.get(Env.getCtx(), p_order.getM_Warehouse_ID());
			if (wh != null)
			{
				locator = wh.getDefaultLocator();
			}
		}
		// Validate Warehouse
		if (locator == null || locator.getM_Warehouse_ID() != getM_Warehouse_ID())
		{
			locator = MWarehouse.get(Env.getCtx(), getM_Warehouse_ID()).getDefaultLocator();
		}
		
		KeyNamePair pp = null ;
		if (locator != null)
		{
			pp = new KeyNamePair(locator.get_ID(), locator.getValue());
		}
		return pp;
	}

}
