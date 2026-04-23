/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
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
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/

/***********************************************************************
 * 																		*
 * @work- This form to create payment for one or more than one invoice  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 10 , 2017 									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.ValueChangeEvent;

import org.compiere.model.MCharge;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.adempiere.webui.apps.AEnv;
/*
 * Author: Ayesha
 */
public class WInvLineListViewOnly extends Window implements EventListener<Event> , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WInvLineListViewOnly.class);
	
	/**	List of all selectors		*/
	private ArrayList<Checkbox> m_selectionList = new ArrayList<>();
	private ArrayList<Vector<Object>> invList = new ArrayList<>();
	private ArrayList<Integer> invIDList = new ArrayList<>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	private Grid grptotalPanelLayout = new Grid();
	private Rows productRows = grptotalPanelLayout.newRows();
	private Row productRow=null;
	private Row productColRow=null;
	
	private Groupbox grptotalPanel = new Groupbox();		
	private Panel parameterPanel = new Panel();
	private Panel summaryListPanel = new Panel();	
	
	private Label soLabel = new Label("Invoice  No");
	private Label soField = new Label();
	
	private Label grandTotalLabel = new Label("Grand Total");
	private Label grandTotalField = new Label();
	
	private Label soDateLabel = new Label("Invoice Date");
	private WDateEditor soDateField = new WDateEditor();

	private int C_Invoice_ID=0;

	private Checkbox cb = new Checkbox();
	private DecimalFormat df = new DecimalFormat("#,###.00");

	private int	m_WindowNo;

	/////////////////////////////////////////////////////////////
	
	public WInvLineListViewOnly()
	{
	}

	public WInvLineListViewOnly(int window_no, int inv_ID, ArrayList<Object> lMap)
	{
		m_WindowNo=window_no;
		C_Invoice_ID=inv_ID;
		initForm();
		this.setHeight("60%");
		this.setWidth("80%");

		AEnv.showWindow(this);
	}

	
	protected void initForm()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel.addActionListener(Events.ON_CLICK, this);
			 createMainPanel();
			 createSelectionPanel();
			 addOrderLine();
			 ArrayList<Integer> billInv_List = getOrderLine();
			 for(int i=0;i<billInv_List.size();i++){
				 int bill_MR_ID = (Integer)billInv_List.get(i);
				 addOrderLineDetail(i+1,bill_MR_ID);

			 }
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	
	private ArrayList<Integer> getOrderLine(){
		
		ArrayList<Integer> data1 = new ArrayList<>();

		String sql = "Select C_InvoiceLine_ID from C_InvoiceLine where C_Invoice_ID= "+C_Invoice_ID+" "
				+ " and isActive='Y' " //and M_Product_ID > 0 "
				+ " order by line";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return data1;
	}

	/**************************************************************************
	 * 	Create Selection Panel
	 */
	 MInvoice inv= null;
	private void createSelectionPanel ()
	{
		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

        inv= new MInvoice(Env.getCtx(),C_Invoice_ID,null);

		row1.appendCellChild(soLabel,1);
		row1.appendCellChild(soField,2);
		soField.setValue(inv.getDocumentNo());		

		row1.appendCellChild(soDateLabel,1);
		row1.appendCellChild(soDateField.getComponent(),2);
		soDateField.setValue(inv.getDateAcct());	
		soDateField.setReadWrite(false);
		
		Label t = new Label("Currency");
		row1.appendCellChild(t,1);
		t = new Label(inv.getC_Currency().getISO_Code());
		row1.appendCellChild(t,2);

		row1.appendCellChild(grandTotalLabel,1);
		row1.appendCellChild(grandTotalField,2);
		grandTotalField.setValue(""+inv.getGrandTotal());	
		
		
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		this.getChildren().clear();

		m_selectionList.clear();
		this.appendChild(grpSelectionPanel);
		
		Caption c1=new Caption("Invoice");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("Invoice Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:54%; width:100%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grptotalPanel);		
		
		confirmPanel.setStyle("height:30px; width:12.5%;top:75%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);	
		
	}	//	createMainPanel
	
	public void addOrderLine(){
		
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		
		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		
		Caption title2 = new Caption("Invoice Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);

		t=new Label("Line No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Product");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Charge");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Description");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);

		t=new Label("Unit Price");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Total Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Tax Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Grand total ["+inv.getC_Currency().getISO_Code()+"] ");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);

	}
	private void addOrderLineDetail (int sl,int C_InvoiceLine_ID)
	{
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);
		
		MInvoiceLine ol=new MInvoiceLine(Env.getCtx(),C_InvoiceLine_ID,null);
		MProduct mp=new MProduct(Env.getCtx(),ol.getM_Product_ID(),null);
		MCharge charge= new MCharge(Env.getCtx(),ol.getC_Charge_ID(),null);
		
		String aa="";
		
        aa=String.valueOf(ol.getLine());
        Label lineLabel=new Label(aa);
        productColRow.appendCellChild(lineLabel,1);
        
        if(ol.getM_Product_ID() >0 ) {
	        aa=String.valueOf(mp.getValue()+"-"+mp.getName());
	        productColRow.appendCellChild(new Label(aa),2);
        }else {
        	aa="";
 	        productColRow.appendCellChild(new Label(aa),2);
        }
        
        if(ol.getC_Charge_ID() > 0 ) {
        	aa=String.valueOf(charge.getName());
	        productColRow.appendCellChild(new Label(aa),2);
        }else {
        	aa="";
 	        productColRow.appendCellChild(new Label(aa),2);
        }
        
        aa= "";
        if(ol.getDescription() != null && ol.getDescription().equals("null")) {
        	aa=String.valueOf(ol.getDescription());
        }
        productColRow.appendCellChild(new Label(aa),2);
        
        aa=""+ol.getQtyEntered().setScale(2, RoundingMode.HALF_UP);
        productColRow.appendCellChild(new Label(aa).rightAlign(),1);
        
        aa=""+df.format(ol.getPriceEntered().setScale(2, RoundingMode.HALF_UP));
        productColRow.appendCellChild(new Label(aa).rightAlign(),1);
         
        BigDecimal totalAmount =  ol.getPriceEntered().multiply(ol.getQtyEntered()).setScale(2, RoundingMode.HALF_UP);
        aa=""+df.format(totalAmount);
        productColRow.appendCellChild(new Label(aa).rightAlign(),1);
        
        BigDecimal taxAmount = totalAmount.multiply( ol.getC_Tax().getRate().divide(Env.ONEHUNDRED,10,BigDecimal.ROUND_HALF_EVEN) ) ;
        aa=""+df.format( taxAmount.setScale(2, RoundingMode.HALF_UP));
        productColRow.appendCellChild(new Label(aa).rightAlign(),1);
          
        BigDecimal grandAmount =totalAmount.add(taxAmount);
        aa=""+df.format(grandAmount.setScale(2, RoundingMode.HALF_UP));
        productColRow.appendCellChild(new Label(aa).rightAlign(),1);
                
	}	//	addDisplay
	

	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());

		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			dispose();
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
		}
			
	}

	
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object source =e.getSource();
		
		if(name.equals("toBeShippedQty")){
			
			BigDecimal prevOxyQty=Env.ZERO;
			BigDecimal newOxyQty=Env.ZERO;
			BigDecimal OrderQty=Env.ZERO;
			BigDecimal newOrderQty=Env.ZERO;
			for (int i = 0; i < invList.size(); i++)
			{
				Vector<Object> line= invList.get(i);
				int C_OrderLine_ID=(Integer)line.get(0);
				WNumberEditor toBeShippedQty=(WNumberEditor)line.get(1);	
				MOrderLine ol=new MOrderLine(Env.getCtx(),C_OrderLine_ID,null);
				
				if(toBeShippedQty==source && ol.getLine() < 9000000) {					
					newOrderQty = (BigDecimal)toBeShippedQty.getValue();
					line.set(1,toBeShippedQty);
					invList.set(i, line);					
					
					OrderQty = ol.getQtyOrdered();
					
					break;
				}
				
			}
			for (int i = 0; i < invList.size(); i++)
			{
				Vector<Object> line = invList.get(i);
				int C_OrderLine_ID=(Integer)line.get(0);
				WNumberEditor toBeShippedQty=(WNumberEditor)line.get(1);	
				MOrderLine ol=new MOrderLine(Env.getCtx(),C_OrderLine_ID,null);
				
				if( ol.getLine() >= 9000000) {

					prevOxyQty= ol.getQtyOrdered(); //(BigDecimal)toBeShippedQty.getValue();
					newOxyQty= (prevOxyQty.divide(OrderQty ,10, RoundingMode.HALF_UP)).multiply(newOrderQty);
					newOxyQty=newOxyQty.setScale(0, RoundingMode.HALF_UP);
					
					toBeShippedQty.setValue(newOxyQty);
					line.set(1,toBeShippedQty);
					invList.set(i, line);
				}				
			}
		}		
	}   //  vetoableChange
	
		
	/**************************************************************************
	 *  Lock User Interface.
	 *  Called from the Worker before processing
	 *  @param pi process info
	 */
	public void lockUI ()
	{
		Clients.showBusy("Processing...");
	}   //  lockUI

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		Clients.showBusy(null);
	}   //  unlockUI


	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
	
}