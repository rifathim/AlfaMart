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

/**
 * WProductConversion 
 * @author	Ayesha Siddika Suchi
 * @date	May 30 , 2024
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MPeriodControl;
import org.compiere.model.MProduct;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRole;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.model.MProductExt;
import org.sysnova.model.X_T_HSCode;
import org.sysnova.model.X_T_IOC;
import org.sysnova.model.X_T_IOCLine;
import org.sysnova.model.X_T_Note_Adjustment;
import org.sysnova.model.X_T_Note_AdjustmentLine;
import org.sysnova.model.X_T_OtherNoteAdjustments;
import org.sysnova.model.MProductExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;

public class WNoteAdjustment extends CustomViewFormFactory implements IFormController, EventListener<Event>, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WNoteAdjustment.class);

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	String versionNo = "v1 20 Dec 2024";

	/** Optional Transaction */
	private String m_trxName = null;
	Properties ctx = Env.getCtx();
	Trx trx = null;
	private String info = "";
	String trxName = "NoteAdjustment";
	boolean isSave = false;
	boolean isEntered = false;
	String errorMsg = "";
	///////////////////////////////////////////////////////////
	// panel 1
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();

	private Groupbox grpSelectProd = new Groupbox();
	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;

	Panel productListPanel = new Panel();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	private Groupbox grpSelectProd2 = new Groupbox();
	Panel productListPanel2 = new Panel();
	Grid productLayout2 = new Grid();
	Rows productRows2 = productLayout2.newRows();
	Row productRow2 = null;

	Panel HeaderPanel2 = new Panel();
	Grid entryPanelLayout2 = new Grid();
	Rows productRows3 = entryPanelLayout2.newRows();
	Row productColRow3 = null;

	private Groupbox grpSelectProd3 = new Groupbox();
	Panel productListPanel4 = new Panel();
	Panel productListPanel5 = new Panel();
	Grid productLayout4 = new Grid();
	Rows productRows4 = productLayout4.newRows();
	Row productRow4 = null;
	Grid productLayout5 = new Grid();
	Rows productcol4 = productLayout5.newRows();
	Row productColRow4 = null;

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	//
	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private int AD_Org_ID = 0;

	private Label lblEntrydate = new Label(" Entry date");
	private WSearchEditor FinishedproductSearch = null;
	private int Finished_M_Product_ID = 0;

	private Label lblProductUnit = new Label("Unit");
	private Label lblProductUnitVal = new Label("");
	private int C_UOM_ID = 0;

	private Label lblHSCode = new Label("HS Code");
	private Label lblHSCodeVal = new Label("");
	private int HS_Code_ID = 0;

	private Label fromDateLabel = new Label();
	private WDateEditor entrydateField = new WDateEditor();
	private Label periodLabel = new Label("VAT Period");
	private WTableDirEditor c_periodField;

	private Label validFromdateLabel = new Label("Valid From");
	private WDateEditor validFromdateField = new WDateEditor();

	private Label toDateLabel = new Label("To date");
	private WDateEditor toDateField = new WDateEditor();

	private Label bomLabel = new Label("BOM");
	private Listbox bomField = new Listbox();
	private int bom_ID = 0;

	private Label existingIOCLabel = new Label("Existing IOC");
	private Listbox ExistingIOCField = new Listbox();
	int T_IOC_ID = 0;

	private ArrayList note32List = new ArrayList();
	private ArrayList note27List = new ArrayList();
	private ArrayList adjustmentFullList = new ArrayList();
	private ArrayList BOMproductList = new ArrayList();

	int AD_Client_ID = 0;
	Timestamp validFrom = null;
	BigDecimal totalConsumptionAmt = Env.ZERO;
	BigDecimal totalValueAdditionAmt = Env.ZERO;
	BigDecimal totalFGAmt = Env.ZERO;
	boolean isDisable = false;
	///////////////////////////////////////////////////////////

	public WNoteAdjustment() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createMainPanel();
			createSelectionPanel();
			addConsumedProductLinesPanel(false);
			addTotalPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	/**
	 * Dispose
	 */
	public void dispose() {

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
		if (grpSelectProd2 != null)
			grpSelectProd2.getChildren().clear();
		if (grpSelectProd3 != null) // total
			grpSelectProd3.getChildren().clear();

		note32List.clear();
		note27List.clear();
		adjustmentFullList.clear();

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */
	MLookup lookupProductAll = null;
	MLookup lookupProductService = null;
	String AD_OrgName;
	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
		AD_OrgName="";
		if(AD_Org_ID>1) {
			MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, get_TrxName());
			AD_OrgName=org.getName();
		}
		entrydateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		//validFromdateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//validFrom = (Timestamp) validFromdateField.getValue();

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		MLookup c_periodFieldL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 837, DisplayType.TableDir);
		c_periodField = new WTableDirEditor("C_Period_ID", false, false, true, c_periodFieldL);
		c_periodField.addValueChangeListener(this);

		int AD_Column_ID = 1402;
		lookupProductAll = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		FinishedproductSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProductAll);
		FinishedproductSearch.addValueChangeListener(this);

		String ValidationCode = " M_Product.isActive = 'Y' and M_Product.producttype in  ('E','S') ";
		lookupProductService = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "M_Product_ID", 0, false, ValidationCode);

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("BIN");
		orgLabel.setTooltiptext(versionNo);
		fromDateLabel.setText("From date");

		Caption caption = new Caption("Monthend Note Adjustment Information");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.appendChild(parameterLayout);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#F6F5FF");

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 4);
		orgField.getComponent().setValue("" + AD_OrgName);
		orgField.addValueChangeListener(this);
		
		
		row1.appendCellChild(lblEntrydate, 1);
		row1.appendCellChild(entrydateField.getComponent(), 2);
		
		row1.appendCellChild(periodLabel, 1);
		row1.appendCellChild(c_periodField.getComponent(), 4);
		c_periodField.addValueChangeListener(this);

		row1.appendCellChild(fromDateLabel, 1);
		row1.appendCellChild(validFromdateField.getComponent(), 2);
		validFromdateField.setReadWrite(false);

		row1.appendCellChild(toDateLabel, 1);
		row1.appendCellChild(toDateField.getComponent(), 2);
		toDateField.setReadWrite(false);

		grpSelectionPanel.appendChild(caption);
		confirmPanel.setEnabled("Ok", false);
		orgLabel.setStyle("font-weight:bold");
		lblEntrydate.setStyle("font-weight:bold");
		periodLabel.setStyle("font-weight:bold");
		fromDateLabel.setStyle("font-weight:bold");
		toDateLabel.setStyle("font-weight:bold");

	} // createSelectionPanel

	private KeyNamePair[] getExistingIOC(int finished_M_Product_ID, Timestamp validFrom) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "select ti.t_ioc_id,ti.validfrom::date from t_ioc ti	where AD_Client_ID = " + AD_Client_ID
				+ " and ti.m_product_id = " + finished_M_Product_ID + " order by ti.validfrom::date ";
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getBOM(int produce_M_Product_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "select ppb.pp_product_bom_id,ppb.name from pp_product_bom ppb " + "	where AD_Client_ID = "
				+ AD_Client_ID + " and ppb.m_product_id = " + produce_M_Product_ID;
		return DB.getKeyNamePairs(sql, true);
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		form.getChildren().clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		//form.appendChild(grpSelectProd2);
		//form.appendChild(grpSelectProd3);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products In Location"));
		grpSelectProd.getChildren().clear();

		grpSelectionPanel
				.setStyle("background-color: #f0eeff;top:0%; width:99%;position:absolute; overflow:auto");
		grpSelectProd
				.setStyle("background-color: #f0eeff;height:84%;top:13%; width:99%;position:absolute; overflow:auto");
		grpSelectProd2.setStyle(
				"background-color: #f0eeff;height:35%;top:60%;width:60%;left:0%;position:absolute; overflow:auto");
		grpSelectProd3.setStyle(
				"background-color: #f0eeff;height:35%;top:60%;width:39%;left:60%;position:absolute; overflow:auto");
		confirmPanel.setStyle(
				"background-color: #f0eeff;height:1%; width:100%;top:95%; position:absolute; right:2%;overflow:auto");

		confirmPanel.setEnabled("Ok", true);
	} // createMainPanel

	private void addConsumedProductLinesPanel(Boolean isisReadWrite) {
		// add 5 lines
		add2BlankLineNote32(isisReadWrite);
		dispose();
		addHeader(isisReadWrite);
		add2BlankLineNote27(isisReadWrite);
		add27Lines();
		add2BlankLineNote32(isisReadWrite);
	}
	private void add2BlankLineNote27(Boolean isisReadWrite) {
		for (int i = 0; i < 2; i++) {

			Textbox challanNOtxtField = new Textbox();//new WNumberEditor("AD_Org_ID", false, false, true, orgL);
			WNumberEditor vatEditor = new WNumberEditor("Note27vatEditor", false, false, true, DisplayType.Amount, Msg.translate(Env.getCtx(), "Note27vatEditor"));
			WNumberEditor amountEditor = new WNumberEditor();
			WDateEditor challandateField = new WDateEditor();
			//WNumberEditor vatEditor =  new WNumberEditor();
			WNumberEditor sdEditor = new WNumberEditor();
			Textbox notetxtField = new Textbox();;
			Vector line = new Vector();
			line.add(challanNOtxtField);
			line.add(challandateField);
			line.add(amountEditor);
			line.add(vatEditor); // lineID 3
			line.add(sdEditor);
			line.add(notetxtField);
			line.add(isisReadWrite);
			note27List.add(line);
			vatEditor.addValueChangeListener(this);
		}
	}

	private void add2BlankLineNote32(Boolean isisReadWrite) {
		for (int i = 0; i < 2; i++) {

			Textbox challanNOtxtField = new Textbox();
			WNumberEditor amountEditor = new WNumberEditor();
			WDateEditor challandateField = new WDateEditor();
			WNumberEditor vatEditor = new WNumberEditor("Note32vatEditor", false, false, true, DisplayType.Amount, Msg.translate(Env.getCtx(), "Note32vatEditor"));
			WNumberEditor sdEditor = new WNumberEditor();
			Textbox notetxtField = new Textbox();;
			Vector line = new Vector();
			line.add(challanNOtxtField);
			line.add(challandateField);
			line.add(amountEditor);
			line.add(vatEditor); // lineID 3
			line.add(sdEditor);
			line.add(notetxtField);
			line.add(isisReadWrite);
			note32List.add(line);
			vatEditor.addValueChangeListener(this);
		}
	}

	public void addHeader(Boolean isisReadWrite) {

		grpSelectProd.getChildren().clear();
		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}
		
		if (HeaderPanel != null) {
			HeaderPanel.getChildren().clear();
		}

		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}
		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		
		if(adjustmentFullList.size()<1) {
			addAdjustmentList(isisReadWrite,27,"Any Other Adjustments (please specify below)");
			addAdjustmentList(isisReadWrite,32,"Any Other Adjustments (please specify below)");
			addAdjustmentList(isisReadWrite,38,"Supplementary Duty Against Issuance of Debit Note");
			addAdjustmentList(isisReadWrite,39,"Supplementary Duty Against Issuance of Credit Note");
			addAdjustmentList(isisReadWrite,40,"Supplementary Duty Paid on Inputs Against Exports");
			addAdjustmentList(isisReadWrite,41,"Interest on Overdue VAT (Based on note 35)");
			addAdjustmentList(isisReadWrite,42,"Interest on Overdue SD (Based on note 37)");
			addAdjustmentList(isisReadWrite,43,"Fine/Penalty for Non-submission of Return");
			addAdjustmentList(isisReadWrite,44,"Other Fine/Penalty/Interest");
			addAdjustmentList(isisReadWrite,45,"Payable Excise Duty");
			addAdjustmentList(isisReadWrite,46,"Payable Development Surcharge");
			addAdjustmentList(isisReadWrite,47,"Payable ICT Development Surcharge");
			addAdjustmentList(isisReadWrite,48,"Payable Health Care Surcharge");
			addAdjustmentList(isisReadWrite,49,"Payable Environmental Protection Surcharge");
			addAdjustmentList(isisReadWrite,65,"Not Approved Amount of VAT in Refund Module (If any))");
			addAdjustmentList(isisReadWrite,66,"Not Approved Amount of SD in Refund Module (If any)");
			addAdjustmentList(isisReadWrite,67,"Requested Amount for Refund (VAT)");
			addAdjustmentList(isisReadWrite,68,"Requested Amount for Refund (SD)");
		}
		
		

		if (adjustmentFullList != null && adjustmentFullList.size() > 0) {
			productColRow1 = productRows1.newRow();
			//productColRow1.setStyle("background-color: #c6efeb;color:#800000; width:100%;font-weight:bold;height:30px;border-bottom:none");
			productColRow1.setStyle("background-color: #c6efeb;color:#800000;font-weight:bold;height:30px;border-bottom:none");

			Label t = new Label("Note No");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Name");
			productColRow1.appendCellChild(t, 6);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Amount");
			productColRow1.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Description");
			productColRow1.appendCellChild(t, 6);
			t.setStyle("font-weight: bold;color:#666699");
				

			// ========for extra panel

			Caption caption = new Caption("Monthend Note Adjustment Details"); 
			grpSelectProd.appendChild(caption);

			grpSelectProd.appendChild(HeaderPanel);
			HeaderPanel.appendChild(entryPanelLayout);
			HeaderPanel.setStyle("height:32px;width:100%");
			
			// end

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:50%; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			
			for (int i = 0; i < adjustmentFullList.size(); i++) {
				Vector productLine = (Vector) adjustmentFullList.get(i);
				NoteAdjustmentLine(productLine, i);
			}
		}
		if (productListPanel2 != null) {
			productListPanel2.getChildren().clear();
		}
		
		HeaderPanel2.appendChild(entryPanelLayout2);
		HeaderPanel2.setStyle("height:50px;width:100%;");
		grpSelectProd.appendChild(HeaderPanel2);
		
		grpSelectProd.appendChild(productListPanel2);
		productListPanel2.setStyle("height:8%; width:100%; overflow:auto");
		productListPanel2.appendChild(productLayout2);
		
		
	} // addBOMLines

	private void NoteAdjustmentLine(Vector productLine, int i) {

		int noteNo=(int) productLine.get(0);
		String name=(String) productLine.get(1);
		WNumberEditor amount = (WNumberEditor) productLine.get(2);
		Textbox desc = (Textbox) productLine.get(3);
		desc.setStyle("width: 400px");
		desc.setMultiline(true);
		Boolean isisReadWrite=(Boolean) productLine.get(4);
		amount.setReadWrite(isisReadWrite);
		desc.setEnabled(isisReadWrite);
		if(noteNo==32|| noteNo==27)
			amount.setReadWrite(false);// cames from below
		productRow = productRows.newRow();
		if (i % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		productRow.appendCellChild(new Label(""+noteNo), 2);
		productRow.appendCellChild(new Label(""+name), 6);

		productRow.appendCellChild(amount.getComponent(), 2);
		productRow.appendCellChild(desc, 6);
		
	}

	public void add27Lines() {

		//grpSelectProd2.getChildren().clear();
		if (productRows2 != null) {
			productRows2.getChildren().clear();
		}

		if (productRow2 != null) {
			productRow2.getChildren().clear();
		}
		
		if (productRows3 != null) {
			productRows3.getChildren().clear();
		}
		if (productColRow3 != null) {
			productColRow3.getChildren().clear();
		}

		if (note27List != null && note27List.size() > 0) {
			
			productColRow3 = productRows3.newRow();
			productColRow3.setStyle("background-color: #eeefc6");
			Label tt = new Label("Note 27-Any Other Adjustments (please specify below) Amount");
			productColRow3.appendCellChild(tt, 15);
			tt.setStyle("font-weight: bold;color:#black");
			
			productColRow3 = productRows3.newRow();
			productColRow3.setStyle("background-color: #c6efdc;color:#800000");
			
			Label t = new Label("Challan No");
			productColRow3.appendCellChild(t, 3);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Date");
			productColRow3.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");

			t = new Label("Value");
			productColRow3.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");
			
			t = new Label("VAT");
			productColRow3.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");
			
			t = new Label("SD");
			productColRow3.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699");
			
			t = new Label("Description");
			productColRow3.appendCellChild(t, 4);
			t.setStyle("font-weight: bold;color:#666699");

			Caption caption = new Caption("Value Addition Expenses");
			//grpSelectProd2.appendChild(caption);

			// ========for extra panel
			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < note27List.size(); i++) {
				Vector productLine = (Vector) note27List.get(i);
				addtwentysevenNoteLine(productLine, i);
			}
		}
	} // addBOMLines
	
	private void addTotalPanel() {

		//grpSelectProd3.getChildren().clear();
		if (productRows4 != null) {
			productRows4.getChildren().clear();
		}

		if (productRow4 != null) {
			productRow4.getChildren().clear();
		}
		if (productColRow4 != null) {
			productColRow4.getChildren().clear();
		}

		if (productcol4 != null) {
			productcol4.getChildren().clear();
		}
		if (productListPanel4 != null) {
			productListPanel4.getChildren().clear();
		}
		
		if (productListPanel5 != null) {
			productListPanel5.getChildren().clear();
		}

		grpSelectProd.appendChild(productListPanel4);
		productListPanel4.setStyle("height:58px; width:100%; overflow:auto");
		productListPanel4.appendChild(productLayout4);
		
		grpSelectProd.appendChild(productListPanel5);
		productListPanel5.setStyle("height:8%; width:100%; overflow:auto");
		productListPanel5.appendChild(productLayout5);

		productRow4 = productRows4.newRow();
		productRow4.setStyle("background-color: #eeefc6");
        Label tt = new Label("Note 32-Any Other Adjustments (please specify below) Amount");
        productRow4.appendCellChild(tt, 15);
        tt.setStyle("font-weight: bold;color:#black");
        
        productRow4 = productRows4.newRow();
        productRow4.setStyle("background-color: #c6efdc;color:#800000");
        
        Label t = new Label("Challan No");
        productRow4.appendCellChild(t, 3);
        t.setStyle("font-weight: bold;color:#666699");

        t = new Label("Date");
        productRow4.appendCellChild(t, 2);
        t.setStyle("font-weight: bold;color:#666699");

        t = new Label("Value");
        productRow4.appendCellChild(t, 2);
        t.setStyle("font-weight: bold;color:#666699");
        
        t = new Label("VAT");
        productRow4.appendCellChild(t, 2);
        t.setStyle("font-weight: bold;color:#666699");
        
        t = new Label("SD");
        productRow4.appendCellChild(t, 2);
        t.setStyle("font-weight: bold;color:#666699");
        
        t = new Label("Description");
        productRow4.appendCellChild(t, 4);
        t.setStyle("font-weight: bold;color:#666699");
        
        if (note32List != null && note32List.size() > 0) {
        	for (int i = 0; i < note32List.size(); i++) {
				Vector productLine = (Vector) note32List.get(i);
				add32sevenNoteLine(productLine, i);
			}
        }
	}
	
	private void add32sevenNoteLine(Vector productLine, int i) {
		//
		Textbox challanNOtxtField = (Textbox) productLine.get(0);
		WDateEditor challandateField = (WDateEditor) productLine.get(1);
		WNumberEditor amountEditor = (WNumberEditor) productLine.get(2);
		WNumberEditor vatEditor = (WNumberEditor) productLine.get(3);
		WNumberEditor sdEditor = (WNumberEditor) productLine.get(4);
		Textbox notetxtField = (Textbox) productLine.get(5);
		notetxtField.setStyle("width: 250px");

		Boolean isisReadWrite=(Boolean) productLine.get(6);
		challanNOtxtField.setEnabled(isisReadWrite);
		challandateField.setReadWrite(isisReadWrite);
		amountEditor.setReadWrite(isisReadWrite);
		vatEditor.setReadWrite(isisReadWrite);
		sdEditor.setReadWrite(isisReadWrite);
		notetxtField.setReadonly(!isisReadWrite);
		
		productColRow4 = productcol4.newRow();
		if (i % 2 == 0)
			productColRow4.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow4.setStyle("border-width:0.1px;background: #F5F5F5");

		productColRow4.appendCellChild(challanNOtxtField, 3);
		productColRow4.appendCellChild(challandateField.getComponent(), 2);
		productColRow4.appendCellChild(amountEditor.getComponent(), 2);
		productColRow4.appendCellChild(vatEditor.getComponent(), 2);
		productColRow4.appendCellChild(sdEditor.getComponent(), 2);
		productColRow4.appendCellChild(notetxtField, 4);
		amountEditor.addValueChangeListener(this);
		//challanNOtxtField.addValueChangeListener(this);
	}

	private void addtwentysevenNoteLine(Vector productLine, int i) {
		//
		Textbox challanNOtxtField = (Textbox) productLine.get(0);
		WDateEditor challandateField = (WDateEditor) productLine.get(1);
		WNumberEditor amountEditor = (WNumberEditor) productLine.get(2);
		WNumberEditor vatEditor = (WNumberEditor) productLine.get(3);
		WNumberEditor sdEditor = (WNumberEditor) productLine.get(4);
		Textbox notetxtField = (Textbox) productLine.get(5);
		notetxtField.setStyle("width: 250px");
		Boolean isisReadWrite=(Boolean) productLine.get(6);
		challanNOtxtField.setEnabled(isisReadWrite);
		challandateField.setReadWrite(isisReadWrite);
		amountEditor.setReadWrite(isisReadWrite);
		vatEditor.setReadWrite(isisReadWrite);
		sdEditor.setReadWrite(isisReadWrite);
		notetxtField.setReadonly(!isisReadWrite);
		productRow2 = productRows2.newRow();
		if (i % 2 == 0)
			productRow2.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow2.setStyle("border-width:0.1px;background: #F5F5F5");

		productRow2.appendCellChild(challanNOtxtField, 3);
		productRow2.appendCellChild(challandateField.getComponent(), 2);
		productRow2.appendCellChild(amountEditor.getComponent(), 2);
		productRow2.appendCellChild(vatEditor.getComponent(), 2);
		productRow2.appendCellChild(sdEditor.getComponent(), 2);
		productRow2.appendCellChild(notetxtField, 4);
		amountEditor.addValueChangeListener(this);
		//challanNOtxtField.addValueChangeListener(this);
	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	int c_period_ID=0;
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();

		if (source instanceof Checkbox) {
			cmd_selection(source);
			enableOK();
		} 
		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (isEntered) {
				// return;
			} else {
				isEntered = true;
			}
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed


	private void isCheck() {

		try {
			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				 FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				 isEntered = false;
				 return;
			}
			if (AD_Org_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select BIN");
				isEntered = false;
				return;
			}
			if (c_period_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select VAT Period");
				isEntered = false;
				return;
			}
			if (c_period_ID > 0) {
				String sqll = "select IsSubmitted  from T_ReturnFormData cp where c_period_ID=? AND AD_Org_ID="+AD_Org_ID;
				String IsSubmitted = DB.getSQLValueString(null, sqll, c_period_ID);
				Boolean isSubmit=Boolean.valueOf("Y".equals(IsSubmitted));
				if(isSubmit) {
					MPeriod per = new MPeriod(Env.getCtx(), c_period_ID, get_TrxName());
					FDialog.error(m_WindowNo, form, "FillMandatory", "The VAT return for this month has already been submitted. To enter Monthend Note Adjustment data,"
							+ " please modify the VAT return for "+per.getName());
					isEntered = false;
					return;
				}
			}
			Boolean isselection=false;
			for (int i = 0; i < adjustmentFullList.size(); i++) {
				Vector productLine = (Vector) adjustmentFullList.get(i);
				int noteNo=(int) productLine.get(0);
				WNumberEditor amount = (WNumberEditor) productLine.get(2);
				BigDecimal amt=(BigDecimal) amount.getValue();
				if((amt!=null && amt.signum()==1) && (noteNo==32|| noteNo==27)) {
					Textbox des = (Textbox) productLine.get(3);
					String descVal=(String) des.getValue();
					if(des==null || descVal.length()<2) {
						FDialog.error(m_WindowNo, form, "Mandatory", "Enter Description at Monthend Note Adjustment Details Section For Note No: "+noteNo);
						isEntered = false;
						return;
					}
				}
				if(amt!=null )
					isselection=true;
			}
			
			for (int i = 0; i < note27List.size(); i++) {
				Vector productLine = (Vector) note27List.get(i);
				WNumberEditor vatEditor = (WNumberEditor) productLine.get(3);
				BigDecimal vat=(BigDecimal) vatEditor.getValue();
				WNumberEditor amtEditor = (WNumberEditor) productLine.get(2);
				BigDecimal amt=(BigDecimal) amtEditor.getValue();
				Textbox des = (Textbox) productLine.get(5);
				String descVal=(String) des.getValue();
				if(vat!=null || amt!=null ) {
					if(vat==null) {
						FDialog.error(m_WindowNo, form, "Mandatory", "Enter VAT amount at Note 27-Any Other Adjustments Section");
						isEntered = false;
						return;
					}
					if(amt==null) {
						FDialog.error(m_WindowNo, form, "Mandatory", "Enter Value at Note 27-Any Other Adjustments Section");
						isEntered = false;
						return;
					}
					if(des==null || descVal.length()<2) {
						FDialog.error(m_WindowNo, form, "Mandatory", "Enter Description at Note 27-Any Other Adjustments Section");
						isEntered = false;
						return;
					}
					
				}
				if(amt!=null )
					isselection=true;
			}
			for (int i = 0; i < note32List.size(); i++) {
				Vector productLine = (Vector) note32List.get(i);
				WNumberEditor vatEditor = (WNumberEditor) productLine.get(3);
				BigDecimal vat=(BigDecimal) vatEditor.getValue();
				WNumberEditor amtEditor = (WNumberEditor) productLine.get(2);
				BigDecimal amt=(BigDecimal) amtEditor.getValue();
				Textbox des = (Textbox) productLine.get(5);
				String descVal=(String) des.getValue();
				if(vat!=null || amt!=null ) {
					if(vat==null) {
						FDialog.error(m_WindowNo, form, "Mandatory", "Enter VAT amount at Note 32-Any Other Adjustments Section");
						isEntered = false;
						return;
					}
					if(amt==null) {
						FDialog.error(m_WindowNo, form, "Mandatory", "Enter Value at Note 32-Any Other Adjustments Section");
						isEntered = false;
						return;
					}
					if(des==null || descVal.length()<2) {
						FDialog.error(m_WindowNo, form, "Mandatory", "Enter Description at Note 32-Any Other Adjustments Section");
						isEntered = false;
						return;
					}
					
					
				}
				if(amt!=null )
					isselection=true;
			}
			if(!isselection) {
				FDialog.error(m_WindowNo, form, "Mandatory", "New Data Not Found");
				isEntered = false;
				return;
			}
			String givenMovementList_msg = "<b><font size=2>Confirm Monthend Note Adjustment Data Save?</font></b>";
			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>";

			try {
				FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							try {
								if (!isSave) {
									cmd_save();

									if (isSave) {
										if (info != null && !info.equals("")) {
											FDialog.info(m_WindowNo, form, info);
										}
									} else {
										if (info != null && !info.equals("")) {
											FDialog.error(m_WindowNo, form, "Rollbacked:", errorMsg + info);
											info = "";
										}
									}
									///
									try {
										SessionManager.getAppDesktop().closeActiveWindow();
									} catch (Exception e3) {
										errorMsg = e3.getMessage();
										System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
									}
								} else {
									info = "Record Already Saved.";
									FDialog.info(m_WindowNo, form, info);
								}
								isEntered = false;// 29 July 09

							} catch (Exception e) {
								// TODO: handle exception
							}
						} else {
							isEntered = false;// 29 July 09
							return;
						}

					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			OK = true;
		} else {
			OK = false;
		}
		confirmPanel.setEnabled("Ok", OK);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	private void cmd_selection(Object source) {
		log.log(Level.SEVERE, "not found - " + source);
	} // cmd_selection

	/**
	 * Is Selection Selected
	 * 
	 * @param source CheckBox or RadioButton
	 * @return true if selected
	 */

	private boolean isSelectionSelected(Object source) {
		boolean retValue = false;

		if (source instanceof Checkbox)
			retValue = ((Checkbox) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	} // isSelected

	/**************************************************************************
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */

	// private boolean isSave=false;
	private void cmd_save() throws Exception {
		save_Move();
		// return isSave;
	} // cmd_save

	
	private void save_Move() throws Exception {
		
		int T_Note_Adjustment_ID=0;
		Timestamp ValidFrom = (Timestamp) entrydateField.getValue();
		boolean isCommit = true;
		// start saving
		try {

			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.start();
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}

			if (trx.isActive()) {
				String sql = "select COALESCE(t_note_adjustment_ID,0)  from t_note_adjustment cp where c_period_ID=? AND AD_Org_ID="+AD_Org_ID;
				int t_note_adjustment_ID = DB.getSQLValue (get_TrxName(), sql, c_period_ID);
				if(t_note_adjustment_ID>1) {
					StringBuilder msgdb = new StringBuilder("DELETE FROM t_note_adjustmentline WHERE t_note_adjustment_ID=").append(t_note_adjustment_ID);
					DB.executeUpdateEx(msgdb.toString(), get_TrxName());
					msgdb = new StringBuilder("DELETE FROM t_othernoteadjustments WHERE t_note_adjustment_ID=").append(t_note_adjustment_ID);
					DB.executeUpdateEx(msgdb.toString(), get_TrxName());
					msgdb = new StringBuilder("DELETE FROM t_note_adjustment WHERE t_note_adjustment_ID=").append(t_note_adjustment_ID);
					DB.executeUpdateEx(msgdb.toString(), get_TrxName());
				}
				
				X_T_Note_Adjustment nAdj = new X_T_Note_Adjustment(Env.getCtx(), 0, get_TrxName());
				nAdj.setAD_Org_ID(AD_Org_ID);
				nAdj.setC_Period_ID(c_period_ID);
				nAdj.setDate1(ValidFrom);
				if (!nAdj.save()) {
					isCommit = false;
					info = info + "Monthend Note Adjustment Header not saved. ";
				} else {
					T_Note_Adjustment_ID = nAdj.get_ID();
				}
				
				
				for (int i = 0; i < adjustmentFullList.size() && isCommit; i++) {
	                Vector productLine = (Vector) adjustmentFullList.get(i);
	                int noteNo=(int) productLine.get(0);
	                String name=(String) productLine.get(1);
	                WNumberEditor amount = (WNumberEditor) productLine.get(2);
	                BigDecimal amt=(BigDecimal) amount.getValue();
	                Textbox des = (Textbox) productLine.get(3);
                    String descVal=(String) des.getValue();
                    X_T_Note_AdjustmentLine nAdjLine = new X_T_Note_AdjustmentLine(Env.getCtx(), 0, get_TrxName());
                    nAdjLine.setAD_Org_ID(AD_Org_ID);
                    nAdjLine.setT_Note_Adjustment_ID(T_Note_Adjustment_ID);
                    nAdjLine.setNoteNo(noteNo);
                    nAdjLine.setName(name);
                    nAdjLine.setAmount(amt);
                    nAdjLine.setDescription(descVal);
                    if (!nAdjLine.save()) {
    					isCommit = false;
    					info = info + "Monthend Note Adjustment Line not saved. Note No: "+noteNo;
    				}
	            }
				
				for (int i = 0; i < note27List.size() && isCommit; i++) {
	                Vector productLine = (Vector) note27List.get(i);
	                WNumberEditor vatEditor = (WNumberEditor) productLine.get(3);
	                BigDecimal vat=(BigDecimal) vatEditor.getValue();
	                WNumberEditor amtEditor = (WNumberEditor) productLine.get(2);
	                BigDecimal amt=(BigDecimal) amtEditor.getValue();
	                Textbox des = (Textbox) productLine.get(5);
	                String descVal=(String) des.getValue();
	                WNumberEditor sdEditor = (WNumberEditor) productLine.get(4);
	                BigDecimal sd=(BigDecimal) vatEditor.getValue();
	            	WDateEditor challandateField = (WDateEditor) productLine.get(1);
	            	Timestamp date = (Timestamp) challandateField.getValue();
	                if(vat!=null || amt!=null) {
	                	X_T_OtherNoteAdjustments nAdjLine = new X_T_OtherNoteAdjustments(Env.getCtx(), 0, get_TrxName());
	                    nAdjLine.setAD_Org_ID(AD_Org_ID);
	                    nAdjLine.setT_Note_Adjustment_ID(T_Note_Adjustment_ID);
	                    nAdjLine.setNoteNo(27);
	                    nAdjLine.setAmount(amt);
	                    nAdjLine.setVATAmt(vat);
	                    nAdjLine.setSupplementaryDutyAmt(sd);
	                    nAdjLine.setDate1(date);
	                    nAdjLine.setDescription(descVal);
	                    if (!nAdjLine.save()) {
	    					isCommit = false;
	    					info = info + "Note 27-Any Other Adjustments not saved. Value: "+amt;
	    				} 
	                }
	            }
				for (int i = 0; i < note32List.size() && isCommit; i++) {
	                Vector productLine = (Vector) note32List.get(i);
	                WNumberEditor vatEditor = (WNumberEditor) productLine.get(3);
	                BigDecimal vat=(BigDecimal) vatEditor.getValue();
	                WNumberEditor amtEditor = (WNumberEditor) productLine.get(2);
	                BigDecimal amt=(BigDecimal) amtEditor.getValue();
	                Textbox des = (Textbox) productLine.get(5);
	                String descVal=(String) des.getValue();
	                WNumberEditor sdEditor = (WNumberEditor) productLine.get(4);
	                BigDecimal sd=(BigDecimal) vatEditor.getValue();
	                WDateEditor challandateField = (WDateEditor) productLine.get(1);
	            	Timestamp date = (Timestamp) challandateField.getValue();
	                if(vat!=null || amt!=null) {
	                	X_T_OtherNoteAdjustments nAdjLine = new X_T_OtherNoteAdjustments(Env.getCtx(), 0, get_TrxName());
	                    nAdjLine.setAD_Org_ID(AD_Org_ID);
	                    nAdjLine.setT_Note_Adjustment_ID(T_Note_Adjustment_ID);
	                    nAdjLine.setNoteNo(32);
	                    nAdjLine.setAmount(amt);
	                    nAdjLine.setVATAmt(vat);
	                    nAdjLine.setSupplementaryDutyAmt(sd);
	                    nAdjLine.setDescription(descVal);
	                    nAdjLine.setDate1(date);
	                    if (!nAdjLine.save()) {
	    					isCommit = false;
	    					info = info + "Note 32-Any Other Adjustments not saved. Value: "+amt;
	    				} 
	                }
	            }

				// commit.........
				if (isCommit) {
					trx.commit();
					isSave = true;
					info = info + "Data Saved.";
				} else {
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				}

			} else { // Transaction is not active
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {
			isSave = false;
			try {
				trx.rollback();
			} catch (Exception e1) {
				errorMsg = e1.getMessage();
				info = info + "<br><font color=red>Error: " + e1.getMessage() + "</font>";
			}
			System.out.println("Transaction has rollbacked");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
		} finally {
			if (trx != null)
				trx.close();
			trx = null;
		}

	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (name.equals("Note27vatEditor")) {
			if (value != null) {
				check27List(source, value);
			}
		}
		if (name.equals("Note32vatEditor")) {
			if (value != null) {
				check32List(source, value);
			}
		}
		else if (source == c_periodField) {
			if(c_period_ID>1) {
					
				try {
					FDialog.ask(m_WindowNo, form, "Some data will be changed. Do you want to continue?", new Callback<Boolean>() {
	
						@Override
						public void onCallback(Boolean result) {
							if (result) {
								try {
									periodList();
								} catch (Exception e) {
									// TODO: handle exception
								}
							} else {
								if(c_period_ID>1) {
									MPeriod iocLine = new MPeriod(Env.getCtx(), c_period_ID, get_TrxName());
									c_periodField.getComponent().setValue("" + iocLine.getName());
								}
								
							}
	
						}
					});
				} catch (Exception e2) {
					// TODO: handle exception
				}
				
			}
			else {
				periodList();
			}
		}

		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
		}

	} // vetoableChange
	private void periodList()
	{

		c_period_ID=0;
		Object locatorFieldvalue = c_periodField.getValue();
		c_period_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
		toDateField.setValue(null);
		validFromdateField.setValue(null);
		Boolean isSubmit=false;
		if(c_period_ID>1) {

			String sql = "select COALESCE(t_note_adjustment_ID,0)  from t_note_adjustment cp where c_period_ID=? AND AD_Org_ID="+AD_Org_ID;
			int t_note_adjustment_ID = DB.getSQLValue (null, sql, c_period_ID);
			if(t_note_adjustment_ID>1) {
				if (c_period_ID > 0) {
					String sqll = "select IsSubmitted  from T_ReturnFormData cp where c_period_ID=? AND AD_Org_ID="+AD_Org_ID;
					String IsSubmitted = DB.getSQLValueString(null, sqll, c_period_ID);
					isSubmit=Boolean.valueOf("Y".equals(IsSubmitted));
				}

				X_T_Note_Adjustment nAdj = new X_T_Note_Adjustment(Env.getCtx(), t_note_adjustment_ID, get_TrxName());
				entrydateField.setValue(nAdj.getDate1());   //;
				
				note32List.clear();
				note27List.clear();
				adjustmentFullList.clear();
				sql = "select t_note_adjustmentline_ID  from t_note_adjustmentline cp where isActive='Y' and t_note_adjustment_ID=? order by t_note_adjustmentline_ID";
				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try
				{
					pstmt = DB.prepareStatement(sql, get_TrxName());
					pstmt.setInt(1, t_note_adjustment_ID);
					rs = pstmt.executeQuery();
					while (rs.next()) {
						X_T_Note_AdjustmentLine nAdjline = new X_T_Note_AdjustmentLine(Env.getCtx(), rs.getInt(1), get_TrxName());
						WNumberEditor amount = new WNumberEditor();
						amount.setValue(nAdjline.getAmount());
						Textbox des = new Textbox();
						des.setValue(nAdjline.getDescription());
						
						Vector line = new Vector();
						line.add(nAdjline.getNoteNo());
						line.add(nAdjline.getName());
						line.add(amount);
						line.add(des);
						line.add(!isSubmit);
						adjustmentFullList.add(line);
					}
				}
				catch (Exception ee)
				{
					log.log(Level.SEVERE, sql, ee);
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
				
				sql = "select t_othernoteadjustments_ID  from t_othernoteadjustments cp where isActive='Y' and t_note_adjustment_ID=?";
				pstmt = null;
				rs = null;
				try
				{
					pstmt = DB.prepareStatement(sql, get_TrxName());
					pstmt.setInt(1, t_note_adjustment_ID);
					rs = pstmt.executeQuery();
					while (rs.next()) 
					{
						X_T_OtherNoteAdjustments nAdjline = new X_T_OtherNoteAdjustments(Env.getCtx(), rs.getInt(1), get_TrxName());
						Textbox challanNOtxtField = new Textbox();//new WNumberEditor("AD_Org_ID", false, false, true, orgL);
						WNumberEditor vatEditor = new WNumberEditor();
						WNumberEditor amountEditor = new WNumberEditor();
						WDateEditor challandateField = new WDateEditor();
						WNumberEditor sdEditor = new WNumberEditor();
						Textbox notetxtField = new Textbox();
						
						challanNOtxtField.setValue(nAdjline.getChallanNo());
						vatEditor.setValue(nAdjline.getVATAmt());
						amountEditor.setValue(nAdjline.getAmount());
						challandateField.setValue(nAdjline.getDate1());
						sdEditor.setValue(nAdjline.getSupplementaryDutyAmt());
						notetxtField.setValue(nAdjline.getDescription());
						Vector line = new Vector();
						line.add(challanNOtxtField);
						line.add(challandateField);
						line.add(amountEditor);
						line.add(vatEditor); // lineID 3
						line.add(sdEditor);
						line.add(notetxtField);
						line.add(!isSubmit);
						if(nAdjline.getNoteNo()==27) {
							note27List.add(line);
						}
						else {
							note32List.add(line);
						}
					}
				}
				catch (Exception ee)
				{
					log.log(Level.SEVERE, sql, ee);
				}
				finally
				{
					DB.close(rs, pstmt);
					rs = null; pstmt = null;
				}
			}
			else {
				adjustmentFullList.clear();
				addConsumedProductLinesPanel(true);
				addTotalPanel();
				enableOK();
				confirmPanel.setEnabled("Ok", true);
				setDate();
				return;
			}
			
			addHeader(!isSubmit);
			add2BlankLineNote27(!isSubmit);
			add27Lines();
			add2BlankLineNote32(!isSubmit);
			addTotalPanel();
			setDate();
			confirmPanel.setEnabled("Ok", !isSubmit);
		}
	}
	private void setDate()
	{
		if(c_period_ID>1) {
			String sql = "select startdate ,enddate  from c_period cp where c_period_ID=?";
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try
			{
				pstmt = DB.prepareStatement(sql, get_TrxName());
				pstmt.setInt(1, c_period_ID);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					System.out.println(""+rs.getTimestamp(2));
					toDateField.setValue(rs.getTimestamp(2));
					validFromdateField.setValue(rs.getTimestamp(1));
				}
			}
			catch (Exception ee)
			{
				log.log(Level.SEVERE, sql, ee);
			}
			finally
			{
				DB.close(rs, pstmt);
				rs = null; pstmt = null;
			}
		}
	}
	
	private void check27List(Object source, Object value) {
		boolean isLast = false;
		BigDecimal totalAmt=Env.ZERO;
		int focuspos = 0;
		for (int i = 0; i < note27List.size(); i++) {
			Vector productLine = (Vector) note27List.get(i);
			WNumberEditor amountEditor = (WNumberEditor) productLine.get(3);
			BigDecimal vat=(BigDecimal) amountEditor.getValue();
			if(vat!=null)
				totalAmt = totalAmt.add(vat);
			focuspos=i;
			if (source == amountEditor) {
				if (i == note27List.size() - 1) {
					isLast = true;
				}
			}
			
		}
		if (isLast) {
			add2BlankLineNote27(true);
			add27Lines();
		} else {
			add27Lines();
		}
		//updateConsume_VA_QtyandPrice();
		addTotalPanel();
		if (focuspos >= 0 && isLast) {
			Vector productLine = (Vector) note27List.get(focuspos);
			WNumberEditor amountEditor = (WNumberEditor) productLine.get(4);
			amountEditor.getComponent().setFocus(true);
		}
		Vector productLine = (Vector) adjustmentFullList.get(0);
		WNumberEditor amount = (WNumberEditor) productLine.get(2);
		amount.setValue(totalAmt);
	}
	private void check32List(Object source, Object value) {
		boolean isLast = false;
		BigDecimal totalAmt=Env.ZERO;
		int focuspos = 0;
		for (int i = 0; i < note32List.size(); i++) {
			Vector productLine = (Vector) note32List.get(i);
			WNumberEditor amountEditor = (WNumberEditor) productLine.get(3);
			BigDecimal vat=(BigDecimal) amountEditor.getValue();
			if(vat!=null)
				totalAmt = totalAmt.add(vat);
			focuspos=i;
			if (source == amountEditor) {
				if (i == note32List.size() - 1) {
					isLast = true;
				}
			}
		}
		if (isLast) {
			add2BlankLineNote32(true);
			addTotalPanel();
		} else {
			addTotalPanel();
		}
		if (focuspos >= 0 && isLast) {
			Vector productLine = (Vector) note32List.get(focuspos);
			WNumberEditor amountEditor = (WNumberEditor) productLine.get(4);
			amountEditor.getComponent().setFocus(true);
		}
		Vector productLine = (Vector) adjustmentFullList.get(1);
		WNumberEditor amount = (WNumberEditor) productLine.get(2);
		amount.setValue(totalAmt);
	}

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi process info
	 */
	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi result of execute ASync call
	 */
	public void unlockUI() {
		Clients.showBusy(null);
	} // unlockUI

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 * @author Muntasim
	 * @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception {
		// Muntasim 20 May
		String isPeriodOpen = "";

		Timestamp DateTrx = (Timestamp) entrydateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";

		}
		return isPeriodOpen;
	}

	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
	 */
	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	public String get_TrxName() {
		return m_trxName;
	} // getTrx

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
	}
	private void addAdjustmentList(Boolean isisReadWrite,int noteNo,String Name)
	{
		WNumberEditor amount = new WNumberEditor();
		Textbox des = new Textbox();
		Vector line = new Vector();
		line.add(noteNo);
		line.add(Name);
		line.add(amount);
		line.add(des);
		line.add(isisReadWrite);
		adjustmentFullList.add(line);
	}


}
