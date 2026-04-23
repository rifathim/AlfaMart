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

import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.apps.form.WCreateFromWindow;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Column;
import org.adempiere.webui.component.Columns;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListModelTable;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WLocatorEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridTab;
import org.compiere.model.MColumn;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MInvoice;
import org.compiere.model.MLocatorLookup;
import org.compiere.util.CLogger;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.sysnova.model.MInvoiceExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Center;

/**
 * 
 * @author Fabian Aguilar faaguilar@gmail.com
 *
 */
public class WCreateFromInvoiceToDisposalUI extends CreateFromInvoiceToDisposal implements EventListener<Event>, ValueChangeListener
{
	private WCreateFromWindow window;
	
	public WCreateFromInvoiceToDisposalUI(GridTab tab) 
	{
		super(tab);
		log.info(getGridTab().toString());
		
		window = new WCreateFromWindow(this, getGridTab().getWindowNo());
		
		p_WindowNo = getGridTab().getWindowNo();

		try
		{
			if (!dynInit())
				return;
			zkInit();
			setInitOK(true);
			
			loadInvoice();
			window.tableChanged(null);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
			setInitOK(false);
		}
		AEnv.showWindow(window);
	}
	
	/** Window No               */
	private int p_WindowNo;

	/**	Logger			*/
	private CLogger log = CLogger.getCLogger(getClass());
		
	protected Label Invoice_Label = new Label(Msg.translate(Env.getCtx(), "Invoice"));
	protected WEditor InvoiceLookup;
	
	protected Label Org_Label = new Label(Msg.translate(Env.getCtx(), "Org"));
	protected WTableDirEditor orgLookup;
	
	protected Label locatorLabel = new Label();
	/** Locator parameter field */
	protected WLocatorEditor locatorField = new WLocatorEditor();

	/**
	 *  Dynamic Init
	 *  @throws Exception if Lookups cannot be initialized
	 *  @return true if initialized
	 */
	public boolean dynInit() throws Exception
	{
		log.config("");
		
		super.dynInit();
		//Refresh button
				Button refreshButton = window.getConfirmPanel().createButton(ConfirmPanel.A_REFRESH);
				refreshButton.addEventListener(Events.ON_CLICK, this);
				window.getConfirmPanel().addButton(refreshButton);				
		if (getGridTab().getValue("Ref_Invoice_ID") == null)
		{
			FDialog.error(0, window, "SaveErrorRowNotFound");
			return false;
		}
		if (getGridTab().getValueAsBoolean("IsSOTrx"))
		{
			FDialog.error(p_WindowNo, window, "Only Purchase Invoice");
			return false;
		}
		
		window.setTitle("Create From Invoice");
		
		MLookup lookup = MLookupFactory.get (Env.getCtx(), p_WindowNo, 0, MColumn.getColumn_ID(MInvoiceExt.Table_Name, MInvoiceExt.COLUMNNAME_C_Invoice_ID), DisplayType.Search);
		InvoiceLookup = new WSearchEditor ("C_Invoice_ID", false, false, true, lookup);
		InvoiceLookup.setValue(getGridTab().getValue("Ref_Invoice_ID")); // default
				
		lookup = MLookupFactory.get (Env.getCtx(), p_WindowNo, 0, MColumn.getColumn_ID(MInvoiceExt.Table_Name, MInvoiceExt.COLUMNNAME_AD_Org_ID), DisplayType.TableDir);
		orgLookup = new WTableDirEditor ("AD_Org_ID",false,false,true,lookup);
		orgLookup.setValue(getGridTab().getValue("AD_Org_ID")); // default
		orgLookup.getComponent().addEventListener(Events.ON_CHANGE, this);
		
		MLocatorLookup locator = new MLocatorLookup(Env.getCtx(), p_WindowNo, (String)null);
		locatorField = new WLocatorEditor ("M_Locator_ID", true, false, true, locator, p_WindowNo);
		
		return true;
	}   //  dynInit
	
	protected void zkInit() throws Exception
	{
		Invoice_Label.setText(Msg.getElement(Env.getCtx(), "C_Invoice_ID"));
		Org_Label.setText(Msg.getElement(Env.getCtx(), "AD_Org_ID", false));
		locatorLabel.setText(Msg.translate(Env.getCtx(), "M_Locator_ID"));
        
		Borderlayout parameterLayout = new Borderlayout();
		parameterLayout.setHeight("65px");
		parameterLayout.setWidth("100%");
    	Panel parameterPanel = window.getParameterPanel();
		parameterPanel.appendChild(parameterLayout);
		
		Grid parameterStdLayout = GridFactory.newGridLayout();
    	Panel parameterStdPanel = new Panel();
		parameterStdPanel.appendChild(parameterStdLayout);

		Center center = new Center();
		parameterLayout.appendChild(center);
		center.appendChild(parameterStdPanel);
		
		Columns columns = new Columns();
		parameterStdLayout.appendChild(columns);
		Column column = new Column();
		columns.appendChild(column);		
		column = new Column();
		column.setWidth("15%");
		columns.appendChild(column);
		column.setWidth("35%");
		column = new Column();
		column.setWidth("15%");
		columns.appendChild(column);
		column = new Column();
		column.setWidth("35%");
		columns.appendChild(column);
			
		Rows rows = (Rows) parameterStdLayout.newRows();
		Row row = rows.newRow();
		row.appendChild(Invoice_Label.rightAlign());
		row.appendChild(InvoiceLookup.getComponent());
		row.appendChild(Org_Label.rightAlign());
		row.appendChild(orgLookup.getComponent());
		row = rows.newRow();
		row.appendChild(locatorLabel.rightAlign());
		row.appendChild(locatorField.getComponent());
		locatorField.addValueChangeListener(this);
		
	}

	/**
	 *  Action Listener
	 *  @param e event
	 * @throws Exception 
	 */
	public void onEvent(Event e) throws Exception
	{
		if (log.isLoggable(Level.CONFIG)) log.config("Action=" + e.getTarget().getId());
		if(e.getTarget().equals(window.getConfirmPanel().getButton(ConfirmPanel.A_REFRESH)))
		{
			loadInvoice();
			window.tableChanged(null);
		}
	}

	/**
	 *  Load Data - Order
	 *  @param C_Order_ID Order
	 *  @param forInvoice true if for invoice vs. delivery qty
	 */
	protected void loadInvoice ()
	{
		loadTableOIS(getInvoiceData(InvoiceLookup.getValue(), orgLookup.getValue(),locatorField.getValue()!=null?((Integer)locatorField.getValue()).intValue():0));
	}   //  LoadOrder
	
	/**
	 *  Load Order/Invoice/Shipment data into Table
	 *  @param data data
	 */
	protected void loadTableOIS (Vector<?> data)
	{
		window.getWListbox().clear();
		
		//  Remove previous listeners
		window.getWListbox().getModel().removeTableModelListener(window);
		//  Set Model
		ListModelTable model = new ListModelTable(data);
		model.addTableModelListener(window);
		window.getWListbox().setData(model, getOISColumnNames());
		//
		
		configureMiniTable(window.getWListbox());
	}   //  loadOrder
	
	public void showWindow()
	{
		window.setVisible(true);
	}
	
	public void closeWindow()
	{
		window.dispose();
	}

	@Override
	public Object getWindow() {
		return window;
	}
	
	@Override
	public void valueChange (ValueChangeEvent e)
	{
		if (log.isLoggable(Level.CONFIG)) log.config(e.getPropertyName() + "=" + e.getNewValue());

 		if (e.getPropertyName().equals("M_Locator_ID"))
		{
 			loadInvoice();
			window.tableChanged(null);
		}
	}   //  vetoableChange
}
