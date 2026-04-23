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
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;
import org.adempiere.webui.apps.AEnv;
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
import org.adempiere.webui.component.Tab;
import org.adempiere.webui.component.Tabbox;
import org.adempiere.webui.component.Tabpanel;
import org.adempiere.webui.component.Tabpanels;
import org.adempiere.webui.component.Tabs;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.desktop.IDesktop;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.info.InfoPaymentWindow;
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
import org.sysnova.model.X_T_ReturnFormData;
import org.sysnova.process.Process_Return_Data;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.MouseEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;

public class WReturnSubmitDataVertical extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WReturnSubmitDataVertical.class);

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	String versionNo = "v1 ";

	/** Optional Transaction */
	private String m_trxName = null;
	Properties ctx = Env.getCtx();
	Trx trx = null;
	private String info = "";
	String trxName = "WReturnSubmitData"; // 18 Nov 09
	int statusID = 0; // 17 june 09
	boolean isSave = false; // 12 July 09
	boolean isEntered = false; // 29 July 09
	String errorMsg = "";

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private int AD_Org_ID = 0;

	////////////////////////////// Tab /////////////////////////////
	private Tabbox tabbedPane = new Tabbox();
	private Tabs tabs = new Tabs();
	private Tabpanels tabpanels = new Tabpanels();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	////////////////////////////// end Tab /////////////////////////////
	private int AD_Client_ID = 0;
	private HashMap noteDetailsMap = new HashMap();

	private Button reCalculateBtn = new Button("Re-Calculate");

	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	public WReturnSubmitDataVertical() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}

		// tabbedPane.setSelectedIndex(6);
	} // init

	/**
	 * Dispose
	 */
	public void dispose() {

	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

	} // dynParameter

	private KeyNamePair[] getPeriod() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT C_Period_ID,name  FROM  C_Period  " + " WHERE AD_Client_ID=" + AD_Client_ID
				+ " order by c_year_id,periodno asc";

		return DB.getKeyNamePairs(sql, true);
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	private void createMainPanel() {

		form.getChildren().clear();
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);

		addFormHeader();
		addDetailsPanel();

		grpSelectionPanel.setStyle("background-color: #f0eeff;height:8%");
		grpSelectProd.setStyle("height:87%;overflow:auto;position:absolute;width:100%;top:8%;");
		confirmPanel.setStyle("height:30px; width:12.5%;top:95%; position:absolute;right:2%;overflow:auto");
	} // createMainPanel

	Label t26 = null;
	Label t31 = null;
	
	private void addDetailsPanel() {
		
		Row row1 = null;

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.setStyle("height:96%; width:99%;position:absolute; overflow:auto;");
		EmpListPanel.appendChild(productLayout);
		// part1Tab.appendChild(grpSelectionPanel1);

		// part 1
		row1 = productRows.newRow();
		row1.setStyle("background-color:#d4e6f1;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		Label t = new Label("Part 1: TAXPAYER'S INFORMATION");
		t.setStyle("font-weight:bold;color:blue;text-align:center");
		if (language == 1) {
			t = new Label("অংশ-১: করদাতার তথ্য");
			t.setStyle("font-weight:bold;color:blue;text-align:center;font-size:15px");
		}
		row1.appendCellChild(t, 15);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("1");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("(১)");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 1);

		t = new Label("BIN");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("ব্যবসায় সনাক্তকরণ সংখ্যা (ই-বিন)");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(BINField, 12);
		ZKUpdateUtil.setWidth(BINField, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("2");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("(২)");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 1);

		t = new Label("Name of Taxpayer");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("করদাতার নাম");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(TaxpayerNameField, 12);
		ZKUpdateUtil.setWidth(TaxpayerNameField, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("3");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("(৩)");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 1);

		t = new Label("Address of Taxpayer");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("করদাতার ঠিকানা");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(TaxpayerAddressField, 12);
		ZKUpdateUtil.setWidth(TaxpayerAddressField, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("4");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("(৪)");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 1);

		t = new Label("Type of Ownership");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("মালিকানার প্রকৃতি");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(OwnershipTypeField, 12);
		ZKUpdateUtil.setWidth(OwnershipTypeField, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("5");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("(৫)");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 1);

		t = new Label("Economic Activity");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("অর্থনৈতিক কার্যক্রম এর প্রকৃতি");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(EconomicActivityField, 12);
		ZKUpdateUtil.setWidth(EconomicActivityField, "100%");

		// part 2
		row1 = productRows.newRow();
		row1.setStyle("background-color:#d4e6f1;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		t = new Label("Part 2: RETURN SUBMISSION DATA");
		t.setStyle("font-weight:bold;color:blue;text-align:center");
		if (language == 1) {
			t = new Label("অংশ-২: দাখিলপত্র জমার তথ্য");
			t.setStyle("font-weight:bold;color:blue;text-align:center; font-size: 15px");
		}
		row1.appendCellChild(t, 15);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");
		t = new Label("1");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("(১)");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 1);

		t = new Label("Tax Period");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("কর মেয়াদ");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 2);

		KeyNamePair[] PeriodKeyNamePair = getPeriod();
		TAXperiodField.setRows(1);
		TAXperiodField.setMold("select");
		for (int i = 0; i < PeriodKeyNamePair.length; i++) {
			TAXperiodField.appendItem(PeriodKeyNamePair[i].getName(), PeriodKeyNamePair[i]);
		}
		row1.appendCellChild(TAXperiodField, 12);
		ZKUpdateUtil.setWidth(TAXperiodField, "15%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");
		t = new Label("2");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("(২)");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 1);

		t = new Label("Type of Return");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("দাখিলপত্রের প্রকার");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 2);

		MainReturnfield.setLabel("Main/Original Return ( Section 64 )");
		if (language == 1) {
			MainReturnfield.setLabel("মূল দাখিলপত্র (ধারা-৬৪)");
			MainReturnfield.setStyle("font-size: 15px");
		}
		row1.appendCellChild(MainReturnfield, 12);
		ZKUpdateUtil.setWidth(MainReturnfield, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");
		t = new Label("");
		row1.appendCellChild(t, 3);
		LateReturnfield.setLabel("Late Return ( Section 65 )");
		if (language == 1) {
			LateReturnfield.setLabel("বিলম্বে রিটার্ন দাখিল (ধারা ৬৫)");
			LateReturnfield.setStyle("font-size: 15px");
		}
		row1.appendCellChild(LateReturnfield, 12);
		ZKUpdateUtil.setWidth(LateReturnfield, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");
		t = new Label("");
		row1.appendCellChild(t, 3);
		AmendedReturnfield.setLabel("Amended Return ( Section 66 )");
		if (language == 1) {
			AmendedReturnfield.setLabel("সংশোধিত দাখিলপত্র (ধারা-৬৬)");
			AmendedReturnfield.setStyle("font-size: 15px");
		}
		row1.appendCellChild(AmendedReturnfield, 12);
		ZKUpdateUtil.setWidth(AmendedReturnfield, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");
		t = new Label("");
		row1.appendCellChild(t, 3);
		AlternativeReturnfield.setLabel("Full or Additional or Alternative Return ( Section 67 )");
		if (language == 1) {
			AlternativeReturnfield.setLabel("পূর্ণ, অতিরিক্ত বা বিকল্প দাখিলপত্র (ধারা-৬৭)");
			AlternativeReturnfield.setStyle("font-size: 15px");
		}
		row1.appendCellChild(AlternativeReturnfield, 12);
		ZKUpdateUtil.setWidth(AlternativeReturnfield, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("3");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("(৩)");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 1);

		t = new Label(
				"Any activities in this Tax Period?\n" + "[If Selected “No” Please Fill Only the relevant Part] ");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("বিগত কর মেয়াদে কোনো কার্যক্রম সম্পাদিত হইয়াছে কি?");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 6);
		row1.appendCellChild(AnyActivitiesfield, 8);
		ZKUpdateUtil.setWidth(AnyActivitiesfield, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("4");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("(৪)");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 1);

		t = new Label("Date of Submission");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("পেশের তারিখ");
			t.setStyle("font-weight:bold; font-size: 15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(SubmissionDatefield.getComponent(), 12);

		// part 3
		row1 = productRows.newRow();
		row1.setStyle("background-color:#d4e6f1;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		t = new Label("Part 3: SUPPLY - OUTPUT TAX");
		t.setStyle("font-weight:bold;color:blue;text-align:center");
		if (language == 1) {
			t = new Label("অংশ-৩: সরবরাহ প্রদান - প্রদেয় কর");
			t.setStyle("font-weight:bold;color:blue;text-align:center;font-size:15px");
		}
		row1.appendCellChild(t, 15);

		row1 = productRows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:blue;text-align: center;");

		// header
		t = new Label("Nature of Supply");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("সরবরাহের প্রকৃতি");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 5);

		t = new Label("Note");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("নোট");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("Value (a)");
		t.setStyle("font-weight:bold");

		if (language == 1) {
			t = new Label("মূল্য (ক)");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("SD (b)");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("এসডি (খ)");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("VAT (c)");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("মূসক (গ)");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		// data
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Zero Rated Goods/Service");
		if (language == 1) {
			t = new Label("শুন্যহার বিশিষ্ট পণ্য/সেবা");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 3);

		t = new Label("Direct Export");
		if (language == 1) {
			t = new Label("সরাসরি রপ্তানি");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("1");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("১");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note1_valueField.getComponent(), 2);
		row1.appendCellChild(note1_SDField.getComponent(), 2);
		row1.appendCellChild(note1_VATField.getComponent(), 2);
		row1.appendCellChild(note1_subFormField, 2);
		note1_subFormField.setStyle("color:green;font-weight:bold");
		note1_subFormField.setName("1");
		note1_subFormField.addActionListener(this);
		if (language == 1) {
			note1_subFormField.setLabel("সাবফর্ম-ক");
			note1_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		Vector ln = new Vector();
		ln.add("Zero Rated Goods/Service_Direct Export"); // 0
		ln.add(note1_valueField); // 1
		ln.add(note1_VATField); // 2
		ln.add(note1_SDField); // 3
		ln.add("১"); // 4
		ln.add("শুন্যহার বিশিষ্ট পণ্য/সেবা"); // 5
		noteDetailsMap.put(1, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("Deemed Export");
		if (language == 1) {
			t = new Label("প্রচ্ছন্ন রপ্তানি");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("2");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("২");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note2_valueField.getComponent(), 2);
		row1.appendCellChild(note2_SDField.getComponent(), 2);
		row1.appendCellChild(note2_VATField.getComponent(), 2);
		row1.appendCellChild(note2_subFormField, 2);
		note2_subFormField.setStyle("color:green;font-weight:bold");
		note2_subFormField.setName("2");
		note2_subFormField.addActionListener(this);
		if (language == 1) {
			note2_subFormField.setLabel("সাবফর্ম-ক");
			note2_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Zero Rated Goods/Service_Deemed Export");
		ln.add(note2_valueField);
		ln.add(note2_VATField);
		ln.add(note2_SDField);
		ln.add("২"); // 4
		ln.add("প্রচ্ছন্ন রপ্তানি"); // 5
		noteDetailsMap.put(2, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Exempted Goods/Service");
		if (language == 1) {
			t = new Label("অব্যাহতিপ্রাপ্ত পণ্য/সেবা");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 5);

		t = new Label("3");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৩");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note3_valueField.getComponent(), 2);
		row1.appendCellChild(note3_SDField.getComponent(), 2);
		row1.appendCellChild(note3_VATField.getComponent(), 2);
		row1.appendCellChild(note3_subFormField, 2);
		note3_subFormField.setStyle("color:green;font-weight:bold");
		note3_subFormField.setName("3");
		note3_subFormField.addActionListener(this);
		if (language == 1) {
			note3_subFormField.setLabel("সাবফর্ম-ক");
			note3_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Exempted Goods/Service");
		ln.add(note3_valueField);
		ln.add(note3_VATField);
		ln.add(note3_SDField);
		ln.add("৩"); // 4
		ln.add("অব্যাহতিপ্রাপ্ত পণ্য/সেবা"); // 5
		noteDetailsMap.put(3, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Standard Rated Goods/Service");
		if (language == 1) {
			t = new Label("আদর্শ হারের পণ্য/সেবা");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 5);

		t = new Label("4");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৪");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note4_valueField.getComponent(), 2);
		row1.appendCellChild(note4_SDField.getComponent(), 2);
		row1.appendCellChild(note4_VATField.getComponent(), 2);
		row1.appendCellChild(note4_subFormField, 2);
		note4_subFormField.setStyle("color:green;font-weight:bold");
		note4_subFormField.setName("4");
		note4_subFormField.addActionListener(this);
		if (language == 1) {
			note4_subFormField.setLabel("সাবফর্ম-ক");
			note4_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Standard Rated Goods/Service");
		ln.add(note4_valueField);
		ln.add(note4_VATField);
		ln.add(note4_SDField);
		ln.add("৪"); // 4
		ln.add("আদর্শ হারের পণ্য/সেবা"); // 5
		noteDetailsMap.put(4, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Goods Based on MRP");
		if (language == 1) {
			t = new Label("সর্বোচ্চ খুচরা মূল্যভিত্তিক পণ্য");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 5);

		t = new Label("5");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৫");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note5_valueField.getComponent(), 2);
		row1.appendCellChild(note5_SDField.getComponent(), 2);
		row1.appendCellChild(note5_VATField.getComponent(), 2);
		row1.appendCellChild(note5_subFormField, 2);
		note5_subFormField.setStyle("color:green;font-weight:bold");
		note5_subFormField.setName("5");
		note5_subFormField.addActionListener(this);
		if (language == 1) {
			note5_subFormField.setLabel("সাবফর্ম-ক");
			note5_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Goods Based on MRP");
		ln.add(note5_valueField);
		ln.add(note5_VATField);
		ln.add(note5_SDField);
		ln.add("৫"); // 4
		ln.add("সর্বোচ্চ খুচরা মূল্যভিত্তিক পণ্য"); // 5
		noteDetailsMap.put(5, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Goods/Service Based on Specific VAT");
		if (language == 1) {
			t = new Label("সুনির্দিষ্ট কর ভিত্তিক পণ্য/সেবা");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 5);

		t = new Label("6");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৬");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note6_valueField.getComponent(), 2);
		row1.appendCellChild(note6_SDField.getComponent(), 2);
		row1.appendCellChild(note6_VATField.getComponent(), 2);
		row1.appendCellChild(note6_subFormField, 2);
		note6_subFormField.setStyle("color:green;font-weight:bold");
		note6_subFormField.setName("6");
		note6_subFormField.addActionListener(this);
		if (language == 1) {
			note6_subFormField.setLabel("সাবফর্ম-গ");
			note6_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Goods/Service Based on Specific VAT");
		ln.add(note6_valueField);
		ln.add(note6_VATField);
		ln.add(note6_SDField);
		ln.add("৬"); // 4
		ln.add("সুনির্দিষ্ট কর ভিত্তিক পণ্য/সেবা"); // 5
		noteDetailsMap.put(6, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Goods/Service Other than Standard Rate");
		if (language == 1) {
			t = new Label("আদর্শ করহার ব্যতীত ভিন্ন করহার ভিত্তিক পণ্য/সেবা");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 5);

		t = new Label("7");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৭");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note7_valueField.getComponent(), 2);
		row1.appendCellChild(note7_SDField.getComponent(), 2);
		row1.appendCellChild(note7_VATField.getComponent(), 2);
		row1.appendCellChild(note7_subFormField, 2);
		note7_subFormField.setStyle("color:green;font-weight:bold");
		note7_subFormField.setName("7");
		note7_subFormField.addActionListener(this);
		if (language == 1) {
			note7_subFormField.setLabel("সাবফর্ম-ক");
			note7_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Goods/Service Other than Standard Rate");
		ln.add(note7_valueField);
		ln.add(note7_VATField);
		ln.add(note7_SDField);
		ln.add("৭"); // 4
		ln.add("আদর্শ করহার ব্যতীত ভিন্ন করহার ভিত্তিক পণ্য/সেবা"); // 5
		noteDetailsMap.put(7, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Retail/Wholesale/Trade Based Supply");
		if (language == 1) {
			t = new Label("খুচরা/পাইকারি/ব্যবসায়ী ভিত্তিক সরবরাহ");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 5);

		t = new Label("8");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৮");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note8_valueField.getComponent(), 2);
		row1.appendCellChild(note8_SDField.getComponent(), 2);
		row1.appendCellChild(note8_VATField.getComponent(), 2);
		row1.appendCellChild(note8_subFormField, 2);
		note8_subFormField.setStyle("color:green;font-weight:bold");
		note8_subFormField.setName("8");
		note8_subFormField.addActionListener(this);
		if (language == 1) {
			note8_subFormField.setLabel("সাবফর্ম-খ");
			note8_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Retail/Wholesale/Trade Based Supply");
		ln.add(note8_valueField);
		ln.add(note8_VATField);
		ln.add(note8_SDField);
		ln.add("৮"); // 4
		ln.add("খুচরা/পাইকারি/ব্যবসায়ী ভিত্তিক সরবরাহ"); // 5
		noteDetailsMap.put(8, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Total Sales Value & Total Payable Taxes");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("মোট বিক্রয়মূল্য ও মোট প্রদেয় কর");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 5);

		t = new Label("9");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৯");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note9_valueField.getComponent(), 2);
		row1.appendCellChild(note9_SDField.getComponent(), 2);
		row1.appendCellChild(note9_VATField.getComponent(), 2);
		t = new Label("");
		row1.appendCellChild(t, 2);

		ln = new Vector();
		ln.add("Total Sales Value & Total Payable Taxes");
		ln.add(note9_valueField);
		ln.add(note9_VATField);
		ln.add(note9_SDField);
		ln.add("৯"); // 4
		ln.add("মোট বিক্রয়মূল্য ও মোট প্রদেয় কর"); // 5
		noteDetailsMap.put(9, ln);

		// part 4
		row1 = productRows.newRow();
		row1.setStyle("background-color:#d4e6f1;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		t = new Label("Part 4: PURCHASE - INPUT TAX");
		t.setStyle("font-weight:bold;color:blue;text-align:center");
		if (language == 1) {
			t = new Label("অংশ-৪: ক্রয় - উপকরণ কর");
			t.setStyle("font-weight:bold;color:blue;text-align:center;font-size:15px");
		}
		row1.appendCellChild(t, 15);

		row1 = productRows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		t = new Label("Nature of Purchase");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("ক্রয়ের প্রকৃতি");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 5);

		t = new Label("Note");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("নোট");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("Value (a)");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("মূল্য (ক)	");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 3);

		t = new Label("VAT (b)");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("মূসক (খ)	");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 3);

		t = new Label("");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		// data
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Zero Rated Goods/Service");
		if (language == 1) {
			t = new Label("শুন্যহার বিশিষ্ট পণ্য/সেবা	");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 3);

		t = new Label("Local Purchase");
		if (language == 1) {
			t = new Label("স্থানীয় ক্রয়");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("10");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("১০");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note10_valueField.getComponent(), 3);
		row1.appendCellChild(note10_VATField.getComponent(), 3);
		row1.appendCellChild(note10_subFormField, 2);
		note10_subFormField.setStyle("color:green;font-weight:bold");
		note10_subFormField.setName("10");
		note10_subFormField.addActionListener(this);
		if (language == 1) {
			note10_subFormField.setLabel("সাবফর্ম-ক");
			note10_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Zero Rated Goods/Service_Local Purchase");
		ln.add(note10_valueField);
		ln.add(note10_VATField);
		ln.add(""); // 3
		ln.add("১০"); // 4
		ln.add("স্থানীয় ক্রয়"); // 5
		noteDetailsMap.put(10, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("Import");
		if (language == 1) {
			t = new Label("আমদানি");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("11");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("১১");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note11_valueField.getComponent(), 3);
		row1.appendCellChild(note11_VATField.getComponent(), 3);
		row1.appendCellChild(note11_subFormField, 2);
		note11_subFormField.setStyle("color:green;font-weight:bold");
		note11_subFormField.setName("11");
		note11_subFormField.addActionListener(this);
		if (language == 1) {
			note11_subFormField.setLabel("সাবফর্ম-ক");
			note11_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Zero Rated Goods/Service_Import");
		ln.add(note11_valueField);
		ln.add(note11_VATField);
		ln.add(""); // 3
		ln.add("১১"); // 4
		ln.add("আমদানি"); // 5
		noteDetailsMap.put(11, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Exempted Goods/Service");
		if (language == 1) {
			t = new Label("অব্যাহতিপ্রাপ্ত পণ্য/সেবা");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 3);

		t = new Label("Local Purchase");
		if (language == 1) {
			t = new Label("স্থানীয় ক্রয়");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("12");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("১২");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note12_valueField.getComponent(), 3);
		row1.appendCellChild(note12_VATField.getComponent(), 3);
		row1.appendCellChild(note12_subFormField, 2);
		note12_subFormField.setStyle("color:green;font-weight:bold");
		note12_subFormField.setName("12");
		note12_subFormField.addActionListener(this);
		if (language == 1) {
			note12_subFormField.setLabel("সাবফর্ম-ক");
			note12_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Exempted Goods/Service_Local Purchase");
		ln.add(note12_valueField);
		ln.add(note12_VATField);
		ln.add(""); // 3
		ln.add("১২"); // 4
		ln.add("স্থানীয় ক্রয়"); // 5
		noteDetailsMap.put(12, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("Import");
		if (language == 1) {
			t = new Label("আমদানি");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("13");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("১৩");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note13_valueField.getComponent(), 3);
		row1.appendCellChild(note13_VATField.getComponent(), 3);
		row1.appendCellChild(note13_subFormField, 2);
		note13_subFormField.setStyle("color:green;font-weight:bold");
		note13_subFormField.setName("13");
		note13_subFormField.addActionListener(this);
		if (language == 1) {
			note13_subFormField.setLabel("সাবফর্ম-ক");
			note13_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Exempted Goods/Service_Import");
		ln.add(note13_valueField);
		ln.add(note13_VATField);
		ln.add(""); // 3
		ln.add("১৩"); // 4
		ln.add("আমদানি"); // 5
		noteDetailsMap.put(13, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Standard Rated Goods/Service");
		if (language == 1) {
			t = new Label("আদর্শ হারের পণ্য/সেবা");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 3);

		t = new Label("Local Purchase");
		if (language == 1) {
			t = new Label("স্থানীয় ক্রয়");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("14");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("১৪");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note14_valueField.getComponent(), 3);
		row1.appendCellChild(note14_VATField.getComponent(), 3);
		row1.appendCellChild(note14_subFormField, 2);
		note14_subFormField.setStyle("color:green;font-weight:bold");
		note14_subFormField.setName("14");
		note14_subFormField.addActionListener(this);
		if (language == 1) {
			note14_subFormField.setLabel("সাবফর্ম-ক");
			note14_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Standard Rated Goods/Service_Local Purchase");
		ln.add(note14_valueField);
		ln.add(note14_VATField);
		ln.add(""); // 3
		ln.add("১৪"); // 4
		ln.add("স্থানীয় ক্রয়"); // 5
		noteDetailsMap.put(14, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("Import");
		if (language == 1) {
			t = new Label("আমদানি");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("15");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("১৫");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note15_valueField.getComponent(), 3);
		row1.appendCellChild(note15_VATField.getComponent(), 3);
		row1.appendCellChild(note15_subFormField, 2);
		note15_subFormField.setStyle("color:green;font-weight:bold");
		note15_subFormField.setName("15");
		note15_subFormField.addActionListener(this);
		if (language == 1) {
			note15_subFormField.setLabel("সাবফর্ম-ক");
			note15_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Standard Rated Goods/Service_Import");
		ln.add(note15_valueField);
		ln.add(note15_VATField);
		ln.add(""); // 3
		ln.add("১৫"); // 4
		ln.add("আমদানি"); // 5
		noteDetailsMap.put(15, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Goods/Service Other than Standard Rate");
		if (language == 1) {
			t = new Label("আদর্শ করহার ব্যতীত ভিন্ন করহার ভিত্তিক পণ্য/সেবা");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 3);

		t = new Label("Local Purchase");
		if (language == 1) {
			t = new Label("স্থানীয় ক্রয়");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("16");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("১৬");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note16_valueField.getComponent(), 3);
		row1.appendCellChild(note16_VATField.getComponent(), 3);
		row1.appendCellChild(note16_subFormField, 2);
		note16_subFormField.setStyle("color:green;font-weight:bold");
		note16_subFormField.setName("16");
		note16_subFormField.addActionListener(this);
		if (language == 1) {
			note16_subFormField.setLabel("সাবফর্ম-ক");
			note16_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Goods/Service Other than Standard Rate_Local Purchase");
		ln.add(note16_valueField);
		ln.add(note16_VATField);
		ln.add(""); // 3
		ln.add("১৬"); // 4
		ln.add("স্থানীয় ক্রয়"); // 5
		noteDetailsMap.put(16, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("Import");
		if (language == 1) {
			t = new Label("আমদানি");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("17");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("১৭");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note17_valueField.getComponent(), 3);
		row1.appendCellChild(note17_VATField.getComponent(), 3);
		row1.appendCellChild(note17_subFormField, 2);
		note17_subFormField.setStyle("color:green;font-weight:bold");
		note17_subFormField.setName("17");
		note17_subFormField.addActionListener(this);
		if (language == 1) {
			note17_subFormField.setLabel("সাবফর্ম-ক");
			note17_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Goods/Service Other than Standard Rate_Import");
		ln.add(note17_valueField);
		ln.add(note17_VATField);
		ln.add(""); // 3
		ln.add("১৭"); // 4
		ln.add("আমদানি"); // 5
		noteDetailsMap.put(17, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Goods/Service Based on Specific VAT");
		if (language == 1) {
			t = new Label("সুনির্দিষ্ট কর ভিত্তিক পণ্য/সেবা");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 3);

		t = new Label("Local Purchase");
		if (language == 1) {
			t = new Label("স্থানীয় ক্রয়");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("18");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("১৮");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note18_valueField.getComponent(), 3);
		row1.appendCellChild(note18_VATField.getComponent(), 3);
		row1.appendCellChild(note18_subFormField, 2);
		note18_subFormField.setStyle("color:green;font-weight:bold");
		note18_subFormField.setName("18");
		note18_subFormField.addActionListener(this);
		if (language == 1) {
			note18_subFormField.setLabel("সাবফর্ম-গ");
			note18_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Goods/Service Based on Specific VAT_Local Purchase");
		ln.add(note18_valueField);
		ln.add(note18_VATField);
		ln.add(""); // 3
		ln.add("১৮"); // 4
		ln.add("স্থানীয় ক্রয়"); // 5
		noteDetailsMap.put(18, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Goods/Service Not Admissible for Credit (Local Purchase)");
		if (language == 1) {
			t = new Label("রেয়াতযোগ্য নয় এরূপ পণ্য/সেবা(স্থানীয় ক্রয়)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 3);

		t = new Label("From Turnover Tax Units");
		if (language == 1) {
			t = new Label("টার্ণওভার প্রতিষ্ঠান হইতে");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("19");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("১৯");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note19_valueField.getComponent(), 3);
		row1.appendCellChild(note19_VATField.getComponent(), 3);
		row1.appendCellChild(note19_subFormField, 2);
		note19_subFormField.setStyle("color:green;font-weight:bold");
		note19_subFormField.setName("19");
		note19_subFormField.addActionListener(this);
		if (language == 1) {
			note19_subFormField.setLabel("সাবফর্ম-ক");
			note19_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Goods/Service Not Admissible for Credit (Local Purchase)_From Turnover Tax Units");
		ln.add(note19_valueField);
		ln.add(note19_VATField);
		ln.add(""); // 3
		ln.add("১৯"); // 4
		ln.add("টার্ণওভার প্রতিষ্ঠান হইতে"); // 5
		noteDetailsMap.put(19, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("From Unregistered Entities");
		if (language == 1) {
			t = new Label("অনিবন্ধিত প্রতিষ্ঠান হইতে");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("20");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("২০");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note20_valueField.getComponent(), 3);
		row1.appendCellChild(note20_VATField.getComponent(), 3);
		row1.appendCellChild(note20_subFormField, 2);
		note20_subFormField.setStyle("color:green;font-weight:bold");
		note20_subFormField.setName("20");
		note20_subFormField.addActionListener(this);
		if (language == 1) {
			note20_subFormField.setLabel("সাবফর্ম-ক");
			note20_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Goods/Service Not Admissible for Credit (Local Purchase)_From Unregistered Entities");
		ln.add(note20_valueField);
		ln.add(note20_VATField);
		ln.add(""); // 3
		ln.add("২০"); // 4
		ln.add("অনিবন্ধিত প্রতিষ্ঠান হইতে"); // 5
		noteDetailsMap.put(20, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Goods/Service Not Admissible for Credit (Taxpayers who sell only Exempted / "
				+ "Specific VAT and Goods/Service Other than Standard Rate/Credit not taken within stipulated time)");
		if (language == 1) {
			t = new Label(
					"রেয়াতযোগ্য নয় এরূপ পণ্য/সেবা (যেসকল করদাতা শুধুমাত্র অব্যাহতিপ্রাপ্ত প্রমিত হার ব্যতীত অন্যান্য হারের বিপরীত পন্য/সেবা বিক্রয় করেন)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 3);

		t = new Label("Local Purchase");
		if (language == 1) {
			t = new Label("স্থানীয় ক্রয়");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("21");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("২১");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note21_valueField.getComponent(), 3);
		row1.appendCellChild(note21_VATField.getComponent(), 3);
		row1.appendCellChild(note21_subFormField, 2);
		note21_subFormField.setStyle("color:green;font-weight:bold");
		note21_subFormField.setName("21");
		note21_subFormField.addActionListener(this);
		if (language == 1) {
			note21_subFormField.setLabel("সাবফর্ম-ক");
			note21_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Goods/Service Not Admissible for Credit (Taxpayers who sell only Exempted / "
				+ "Specific VAT and Goods/Service Other than Standard Rate/Credit not taken within stipulated time)_Local Purchase");
		ln.add(note21_valueField);
		ln.add(note21_VATField);
		ln.add(""); // 3
		ln.add("২১"); // 4
		ln.add("স্থানীয় ক্রয়"); // 5
		noteDetailsMap.put(21, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("Import");
		if (language == 1) {
			t = new Label("আমদানি");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("22");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("২২");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note22_valueField.getComponent(), 3);
		row1.appendCellChild(note22_VATField.getComponent(), 3);
		row1.appendCellChild(note22_subFormField, 2);
		note22_subFormField.setStyle("color:green;font-weight:bold");
		note22_subFormField.setName("22");
		note22_subFormField.addActionListener(this);
		if (language == 1) {
			note22_subFormField.setLabel("সাবফর্ম-ক");
			note22_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Goods/Service Not Admissible for Credit (Taxpayers who sell only Exempted / "
				+ "Specific VAT and Goods/Service Other than Standard Rate/Credit not taken within stipulated time)_Import");
		ln.add(note22_valueField);
		ln.add(note22_VATField);
		ln.add(""); // 3
		ln.add("২২"); // 4
		ln.add("আমদানি"); // 5
		noteDetailsMap.put(22, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Total Input Tax Credit");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("মোট উপকরণ কর রেয়াত");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 5);

		t = new Label("23");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("২৩");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note23_valueField.getComponent(), 3);
		row1.appendCellChild(note23_VATField.getComponent(), 3);
		row1.appendCellChild(new Label(""), 2);

		ln = new Vector();
		ln.add("Total Input Tax Credit");
		ln.add(note23_valueField);
		ln.add(note23_VATField);
		ln.add(""); // 3
		ln.add("২৩"); // 4
		ln.add("মোট উপকরণ কর রেয়াত"); // 5
		noteDetailsMap.put(23, ln);

		// part 5
		row1 = productRows.newRow();
		row1.setStyle("background-color:#d4e6f1;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		t = new Label("Part 5: INCREASING ADJUSTMENTS (VAT)");
		t.setStyle("font-weight:bold;color:blue;text-align:center");
		if (language == 1) {
			t = new Label("অংশ-৫:বৃদ্ধিকারী সমন্বয় (মূল্য সংযোজন কর)");
			t.setStyle("font-weight:bold;color:blue;text-align:center;font-size:15px");
		}
		row1.appendCellChild(t, 15);

		row1 = productRows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		t = new Label("Adjustment Details");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("সমন্বয় ঘটনা");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("Note");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("নোট");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("VAT Amount");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("পরিমাণ");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		// data
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Due to VAT Deducted at Source by the supply receiver");
		if (language == 1) {
			t = new Label("সরবরাহ গ্রহীতা কর্তৃক উৎসে কর্তনের জন্য");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("24");
		t.setStyle("text-align: center;");

		if (language == 1) {
			t = new Label("২৪");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note24_VATField.getComponent(), 2);
		row1.appendCellChild(note24_subFormField, 2);
		note24_subFormField.setStyle("color:green;font-weight:bold");
		note24_subFormField.setName("24");
		note24_subFormField.addActionListener(this);
		ZKUpdateUtil.setWidth(note24_VATField.getComponent(), "100%");
		if (language == 1) {
			note24_subFormField.setLabel("সাবফর্ম-ঘ");
			note24_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Due to VAT Deducted at Source by the supply receiver"); // 0
		ln.add(note24_VATField); // 1
		ln.add(""); // 2
		ln.add(""); // 3
		ln.add("২৪"); // 4
		ln.add("সরবরাহ গ্রহীতা কর্তৃক উৎসে কর্তনের জন্য"); // 5
		noteDetailsMap.put(24, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Payment Not Made Through Banking Channel");
		if (language == 1) {
			t = new Label("ব্যাংকিং চ্যানেলে মূল্য পরিশোধিত হয় নাই এমন সরবরাহের জন্য");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("25");
		t.setStyle("text-align: center;");

		if (language == 1) {
			t = new Label("২৫");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note25_VATField.getComponent(), 2);
		ZKUpdateUtil.setWidth(note25_VATField.getComponent(), "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Issuance of Debit Note");
		if (language == 1) {
			t = new Label("ডেবিট নোটের জন্য");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t26 = new Label("26");
		t26.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue;text-align: center;");
		if (language == 1) {
			t26 = new Label("২৬");
			t26.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue;text-align: center;font-size:15px");
		}
		row1.appendCellChild(t26, 2);
		t26.addEventListener(Events.ON_CLICK, this);
        
		row1.appendCellChild(note26_VATField.getComponent(), 2);
		ZKUpdateUtil.setWidth(note26_VATField.getComponent(), "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Any Other Adjustments (please specify below)");
		if (language == 1) {
			t = new Label("অন্যকোনো সমন্বয় ঘটনার জন্য (নিচে বর্ণনা করুন)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("27");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("২৭");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note27_VATField.getComponent(), 2);
		ZKUpdateUtil.setWidth(note27_VATField.getComponent(), "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Total Increasing Adjustment");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("মোট বৃদ্ধিকারী সমন্বয়");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("28");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("২৮");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note28_VATField.getComponent(), 2);
		ZKUpdateUtil.setWidth(note28_VATField.getComponent(), "100%");

		// part 6
		row1 = productRows.newRow();
		row1.setStyle("background-color:#d4e6f1;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		t = new Label("Part 6: DECREASING ADJUSTMENTS (VAT)");
		t.setStyle("font-weight:bold;color:blue;text-align:center");
		if (language == 1) {
			t = new Label("অংশ-৬:হ্রাসকারী সমন্বয় (মূল্য সংযোজন কর)");
			t.setStyle("font-weight:bold;color:blue;text-align:center;font-size:15px");
		}
		row1.appendCellChild(t, 15);

		row1 = productRows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		t = new Label("Adjustment Details");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("সমন্বয় ঘটনা");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("Note");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("নোট");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("VAT Amount");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("পরিমাণ");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		// data
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Due to VAT Deducted at Source from the supplies delivered");
		if (language == 1) {
			t = new Label("প্রদত্ত সরবরাহ হইতে কর্তৃক উৎসে কর্তনের জন্য");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("29");
		t.setStyle("text-align: center;");

		if (language == 1) {
			t = new Label("২৯");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note29_VATField.getComponent(), 2);
		row1.appendCellChild(note29_subFormField, 2);
		note29_subFormField.setStyle("color:green;font-weight:bold");
		ZKUpdateUtil.setWidth(note29_VATField.getComponent(), "100%");
		note29_subFormField.setName("29");
		note29_subFormField.addActionListener(this);
		if (language == 1) {
			note29_subFormField.setLabel("সাবফর্ম-ঙ");
			note29_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Due to VAT Deducted at Source from the supplies delivered");
		ln.add(note29_VATField);
		ln.add(""); // 2
		ln.add(""); // 3
		ln.add("২৯"); // 4
		ln.add("প্রদত্ত সরবরাহ হইতে কর্তৃক উৎসে কর্তনের জন্য"); // 5
		noteDetailsMap.put(29, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Advance Tax Paid at Import Stage");
		if (language == 1) {
			t = new Label("আমদানি পর্যায়ে প্রদেয় আগাম কর");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("30");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৩০");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note30_VATField.getComponent(), 2);
		row1.appendCellChild(note30_subFormField, 2);
		note30_subFormField.setStyle("color:green;font-weight:bold");
		ZKUpdateUtil.setWidth(note30_VATField.getComponent(), "100%");
		note30_subFormField.setName("30");
		note30_subFormField.addActionListener(this);
		if (language == 1) {
			note30_subFormField.setLabel("সাবফর্ম-চ");
			note30_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Advance Tax Paid at Import Stage");
		ln.add(note30_VATField);
		ln.add(""); // 2
		ln.add(""); // 3
		ln.add("৩০"); // 4
		ln.add("আমদানি পর্যায়ে প্রদেয় আগাম কর"); // 5
		noteDetailsMap.put(30, ln);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Issuance of Credit Note");
		if (language == 1) {
			t = new Label("ক্রেডিট নোট ইস্যুর জন্য");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t31 = new Label("31");
		t31.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue;text-align: center;");
		if (language == 1) {
			t31 = new Label("৩১");
			t31.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue;text-align: center;font-size:15px");
		}
		row1.appendCellChild(t31, 2);
		t31.addEventListener(Events.ON_CLICK, this);
	
		row1.appendCellChild(note31_VATField.getComponent(), 2);
		ZKUpdateUtil.setWidth(note31_VATField.getComponent(), "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Any Other Adjustments (please specify below)");
		if (language == 1) {
			t = new Label("অন্যকোনো সমন্বয় ঘটনার জন্য (নিচে বর্ণনা করুন)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("32");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৩২");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note32_VATField.getComponent(), 2);
		ZKUpdateUtil.setWidth(note32_VATField.getComponent(), "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Total Decreasing Adjustment");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("মোট হ্রাসকারী সমন্বয়");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("33");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৩৩");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note33_VATField.getComponent(), 2);
		ZKUpdateUtil.setWidth(note33_VATField.getComponent(), "100%");

		// part 7
		row1 = productRows.newRow();
		row1.setStyle("background-color:#d4e6f1;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		t = new Label("Part 7: NET TAX CALCULATION");
		t.setStyle("font-weight:bold;color:blue;text-align:center");
		if (language == 1) {
			t = new Label("অংশ-৭: নীট কর হিসাব");
			t.setStyle("font-weight:bold;color:blue;text-align:center;font-size:15px");
		}
		row1.appendCellChild(t, 15);

		row1 = productRows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		t = new Label("Items");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("আইটেম");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("Note");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("নোট");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("Amount");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("পরিমাণ");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		// data
		// Row for note 34
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Net Payable VAT for the Tax Period (Section- 45) ( 9C-23B+28-33)");
		if (language == 1) {
			t = new Label(
					"বর্তমান কর মেয়াদে প্রদেয় মোট মূসক (সমাপনী জের এর সহিত সমন্বয় ব্যতীত) (ধারা-৪৫) (৯গ-২৩খ+২৮-৩৩)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("34");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৩৪");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note34_AmountField.getComponent(), 2);

		// Row for note 35
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label(
				"Net Payable VAT for the Tax Period after Adjustment with Closing Balance and balance of form 18.6 [34-(52+56)]");
		if (language == 1) {
			t = new Label(
					"সমাপনী জের এবং মূসক ১৮.৬ হতে প্রাপ্ত জের এর সহিত সমন্বয়ের পর বর্তমান করমেয়াদে প্রদেয় মোট মূসক [৩৪-(৫২+৫৬)]");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("35");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৩৫");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note35_AmountField.getComponent(), 2);

		// Row for note 36
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label(
				"Net Payable Supplementary Duty for the Tax Period (Before adjustment with Closing Balance) [9B+38-(39+40)]");
		if (language == 1) {
			t = new Label(
					"বর্তমান করমেয়াদে প্রদেয় মোট সম্পূরক শুল্ক (সমাপনী জের এর সহিত সমন্বয় ব্যতীত) [৯খ+৩৮-(৩৯+৪০)]");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("36");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৩৬");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note36_AmountField.getComponent(), 2);

		// Row for note 37
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label(
				"Net Payable Supplementary Duty for the Tax Period after Adjusted with Closing Balance and balance of form 18.6 [36-(53+57)]");
		if (language == 1) {
			t = new Label(
					"সমাপনী জের এবং মূসক ১৮.৬ হতে প্রাপ্ত জের এর সহিত সমন্বয়ের পর বর্তমান করমেয়াদে প্রদেয় মোট সম্পূরক শুল্ক [৩৬-(৫৩+৫৭)]");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("37");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৩৭");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note37_AmountField.getComponent(), 2);

		// Row for note 38
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Supplementary Duty Against Issuance of Debit Note");
		if (language == 1) {
			t = new Label("সম্পূরক শুল্ক বৃদ্ধিকারী সমন্বয়");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("38");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৩৮");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note38_AmountField.getComponent(), 2);

		// Row for note 39
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Supplementary Duty Against Issuance of Credit Note");
		if (language == 1) {
			t = new Label("সম্পূরক শুল্ক হ্রাসকারি সমন্বয়");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("39");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৩৯");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note39_AmountField.getComponent(), 2);

		// Row for note 40
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Supplementary Duty Paid on Inputs Against Exports");
		if (language == 1) {
			t = new Label("রপ্তানি পণ্য উৎপাদনে ব্যবহৃত কাঁচামালের বিপরীতে প্রদেয় সম্পূরক শুল্ক");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("40");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৪০");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note40_AmountField.getComponent(), 2);

		// Row for note 41
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Interest on Overdue VAT (Based on note 35)");
		if (language == 1) {
			t = new Label("অপরিশোধিত মূসকের জন্য সুদ (নোট ৩৫ এর ভিত্তিতে)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("41");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৪১");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note41_AmountField.getComponent(), 2);

		// Row for note 42
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Interest on Overdue SD (Based on note 37)");
		if (language == 1) {
			t = new Label("অপরিশোধিত সম্পূরক শুল্ক এর জন্য সুদ (নোট ৩৭ এর ভিত্তিতে)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("42");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৪২");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note42_AmountField.getComponent(), 2);

		// Row for note 43
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Fine/Penalty for Non-submission of Return");
		if (language == 1) {
			t = new Label("সময়মত দাখিলপত্র জমা না দেয়ার জন্য অর্থদণ্ড ও জরিমানা");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("43");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৪৩");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note43_AmountField.getComponent(), 2);

		// Row for note 44
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Other Fine/Penalty/Interest");
		if (language == 1) {
			t = new Label("অন্যান্য অর্থদণ্ড/জরিমানা/সুদ");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("44");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৪৪");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note44_AmountField.getComponent(), 2);

		// Row for note 45
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Payable Excise Duty");
		if (language == 1) {
			t = new Label("আবগারি শুল্ক");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("45");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৪৫");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note45_AmountField.getComponent(), 2);

		// Row for note 46
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Payable Development Surcharge");
		if (language == 1) {
			t = new Label("উন্নয়ন সারচার্জ");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("46");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৪৬");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note46_AmountField.getComponent(), 2);

		// Row for note 47
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Payable ICT Development Surcharge");
		if (language == 1) {
			t = new Label("তথ্য প্রযুক্তি উন্নয়ন সারচার্জ");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("47");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৪৭");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note47_AmountField.getComponent(), 2);

		// Row for note 48
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Payable Health Care Surcharge");
		if (language == 1) {
			t = new Label("স্বাস্থ্য সুরক্ষা সারচার্জ");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("48");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৪৮");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note48_AmountField.getComponent(), 2);

		// Row for note 49
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Payable Environmental Protection Surcharge");
		if (language == 1) {
			t = new Label("পরিবেশ সুরক্ষা সারচার্জ");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("49");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৪৯");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note49_AmountField.getComponent(), 2);

		// Row for note 50
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Net payable VAT for treasury deposit (35+41+43+44)");
		if (language == 1) {
			t = new Label("ট্রেজারী জমার জন্য নীট প্রদেয় মূল্য সংযোজন কর (৩৫+৪১+৪৩+৪৪)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("50");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৫০");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note50_AmountField.getComponent(), 2);

		// Row for note 51
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Net payable SD for treasury deposit (37+42)");
		if (language == 1) {
			t = new Label("ট্রেজারী জমার জন্য নীট প্রদেয় সম্পূরক শুল্ক (৩৭+৪২)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("51");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৫১");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note51_AmountField.getComponent(), 2);

		// Row for note 52
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Closing Balance of Last Tax Period (VAT)");
		if (language == 1) {
			t = new Label("শেষ করমেয়াদের সমাপনী জের (মূল্য সংযোজন কর)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("52");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৫২");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note52_AmountField.getComponent(), 2);

		// Row for note 53
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Closing Balance of Last Tax Period (SD)");
		if (language == 1) {
			t = new Label("শেষ করমেয়াদের সমাপনী জের (সম্পূরক শুল্ক)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("53");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৫৩");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note53_AmountField.getComponent(), 2);

		// part 8
		row1 = productRows.newRow();
		row1.setStyle("background-color:#d4e6f1;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		t = new Label("Part 8: ADJUSTMENT FOR OLD ACCOUNT CURRENT BALANCE");
		t.setStyle("font-weight:bold;color:blue;text-align:center");
		if (language == 1) {
			t = new Label("অংশ-৮: পুরাতন চলতি হিসাবের জের সমন্বয়");
			t.setStyle("font-weight:bold;color:blue;text-align:center;font-size:15px");
		}
		row1.appendCellChild(t, 15);

		row1 = productRows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		t = new Label("Items");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("আইটেম");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("Note");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("নোট");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("Amount");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("পরিমাণ");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		// data
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Remaining Balance (VAT) from Mushak-18.6, [ Rule 118(5)]");
		if (language == 1) {
			t = new Label("মূসক-১৮.৬ হতে অবশিষ্ট জের (মূসক) [বিধি-১১৮(৫)]");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("54");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৫৪");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note54_AmountField.getComponent(), 2);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Remaining Balance (SD) from Mushak-18.6, [ Rule 118(5)]");
		if (language == 1) {
			t = new Label("মূসক-১৮.৬ হতে অবশিষ্ট জের (সম্পূরক শুল্ক) [বিধি-১১৮(৫)]");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("55");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৫৫");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note55_AmountField.getComponent(), 2);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Decreasing Adjustment for Note 54 (up to 10% of Note 34)");
		if (language == 1) {
			t = new Label("নোট ৫৪ হতে হ্রাসকারী সমন্বয় (নোট ৩৪ এর সর্বোচ্চ ৩০%)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("56");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৫৬");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note56_AmountField.getComponent(), 2);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Decreasing Adjustment for Note 55 (up to 10% of Note 36)");
		if (language == 1) {
			t = new Label("নোট ৫৫ হতে হ্রাসকারী সমন্বয় (নোট ৩৬ এর সর্বোচ্চ ৩০%)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("57");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৫৭");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(note57_AmountField.getComponent(), 2);

		// part 9
		row1 = productRows.newRow();
		row1.setStyle("background-color:#d4e6f1;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		t = new Label("Part 9: ACCOUNTS CODE WISE PAYMENT SCHEDULE (TREASURY DEPOSIT)");
		t.setStyle("font-weight:bold;color:blue;text-align:center");
		if (language == 1) {
			t = new Label("অংশ-৯: কর পরিশোধের তফসিল (ট্রেজারী জমা)");
			t.setStyle("font-weight:bold;color:blue;text-align:center;font-size:15px");
		}
		row1.appendCellChild(t, 15);

		row1 = productRows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		t = new Label("Items");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("আইটেম");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 4);

		t = new Label("Note");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("নোট");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("Account Code");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("অর্থনৈতিক কোড");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 5);

		t = new Label("Amount");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("পরিমাণ");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("");
		row1.appendCellChild(t, 2);

		// data

		// Row for note 58
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("VAT Deposit for the Current Tax Period");
		if (language == 1) {
			t = new Label("বর্তমান কর মেয়াদে পরিশোধিত মোট মূসক");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 4);

		t = new Label("58");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৫৮");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note58_AccountCodeField, 5);
		row1.appendCellChild(note58_AmountField.getComponent(), 2);
		row1.appendCellChild(note58_subFormField, 2);
		note58_subFormField.setStyle("color:green;font-weight:bold");

		note58_AccountCodeField.setMultiline(true);
		note58_AccountCodeField.setWidth("100%");

		note58_subFormField.setName("58");
		note58_subFormField.addActionListener(this);

		if (language == 1) {
			note58_subFormField.setLabel("সাবফর্ম-ছ");
			note58_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("VAT Deposit for the Current Tax Period");
		ln.add(note58_AmountField);
		ln.add(""); // 2
		ln.add(""); // 3
		ln.add("৫৮"); // 4
		ln.add("বর্তমান কর মেয়াদে পরিশোধিত মোট মূসক"); // 5
		noteDetailsMap.put(58, ln);

		// Row for note 59
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("SD Deposit for the Current Tax Period");
		if (language == 1) {
			t = new Label("বর্তমান করমেয়াদে পরিশোধিত মোট সম্পূরক শুল্ক");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 4);

		t = new Label("59");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৫৯");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note59_AccountCodeField, 5);
		row1.appendCellChild(note59_AmountField.getComponent(), 2);
		row1.appendCellChild(note59_subFormField, 2);
		note59_subFormField.setStyle("color:green;font-weight:bold");

		note59_AccountCodeField.setMultiline(true);
		note59_AccountCodeField.setWidth("100%");

		note59_subFormField.setName("59");
		note59_subFormField.addActionListener(this);

		if (language == 1) {
			note59_subFormField.setLabel("সাবফর্ম-ছ");
			note59_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("SD Deposit for the Current Tax Period");
		ln.add(note59_AmountField);
		ln.add(""); // 2
		ln.add(""); // 3
		ln.add("৫৯"); // 4
		ln.add("বর্তমান করমেয়াদে পরিশোধিত মোট সম্পূরক শুল্ক"); // 5
		noteDetailsMap.put(59, ln);

		// Row for note 60
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Excise Duty");
		if (language == 1) {
			t = new Label("আবগারি শুল্ক");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 4);

		t = new Label("60");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৬০");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note60_AccountCodeField, 5);
		row1.appendCellChild(note60_AmountField.getComponent(), 2);
		row1.appendCellChild(note60_subFormField, 2);
		note60_subFormField.setStyle("color:green;font-weight:bold");

		note60_AccountCodeField.setMultiline(true);
		note60_AccountCodeField.setWidth("100%");

		note60_subFormField.setName("60");
		note60_subFormField.addActionListener(this);

		if (language == 1) {
			note60_subFormField.setLabel("সাবফর্ম-ছ");
			note60_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Excise Duty");
		ln.add(note60_AmountField);
		ln.add(""); // 2
		ln.add(""); // 3
		ln.add("৬০"); // 4
		ln.add("আবগারি শুল্ক"); // 5
		noteDetailsMap.put(60, ln);

		// Row for note 61
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Development Surcharge");
		if (language == 1) {
			t = new Label("উন্নয়ন সারচার্জ");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 4);

		t = new Label("61");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৬১");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note61_AccountCodeField, 5);
		row1.appendCellChild(note61_AmountField.getComponent(), 2);
		row1.appendCellChild(note61_subFormField, 2);
		note61_subFormField.setStyle("color:green;font-weight:bold");

		note61_AccountCodeField.setMultiline(true);
		note61_AccountCodeField.setWidth("100%");

		note61_subFormField.setName("61");
		note61_subFormField.addActionListener(this);

		if (language == 1) {
			note61_subFormField.setLabel("সাবফর্ম-ছ");
			note61_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Development Surcharge");
		ln.add(note61_AmountField);
		ln.add(""); // 2
		ln.add(""); // 3
		ln.add("৬১"); // 4
		ln.add("উন্নয়ন সারচার্জ"); // 5
		noteDetailsMap.put(61, ln);

		// Row for note 62
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("ICT Development Surcharge");
		if (language == 1) {
			t = new Label("তথ্য প্রযুক্তি উন্নয়ন সারচার্জ");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 4);

		t = new Label("62");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৬২");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note62_AccountCodeField, 5);
		row1.appendCellChild(note62_AmountField.getComponent(), 2);
		row1.appendCellChild(note62_subFormField, 2);
		note62_subFormField.setStyle("color:green;font-weight:bold");

		note62_AccountCodeField.setMultiline(true);
		note62_AccountCodeField.setWidth("100%");

		note62_subFormField.setName("62");
		note62_subFormField.addActionListener(this);

		if (language == 1) {
			note62_subFormField.setLabel("সাবফর্ম-ছ");
			note62_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("ICT Development Surcharge");
		ln.add(note62_AmountField);
		ln.add(""); // 2
		ln.add(""); // 3
		ln.add("৬২"); // 4
		ln.add("তথ্য প্রযুক্তি উন্নয়ন সারচার্জ"); // 5
		noteDetailsMap.put(62, ln);

		// Row for note 63
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Health Care Surcharge");
		if (language == 1) {
			t = new Label("স্বাস্থ্য সুরক্ষা সারচার্জ");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 4);

		t = new Label("63");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৬৩");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note63_AccountCodeField, 5);
		row1.appendCellChild(note63_AmountField.getComponent(), 2);
		row1.appendCellChild(note63_subFormField, 2);
		note63_subFormField.setStyle("color:green;font-weight:bold");

		note63_AccountCodeField.setMultiline(true);
		note63_AccountCodeField.setWidth("100%");

		note63_subFormField.setName("63");
		note63_subFormField.addActionListener(this);

		if (language == 1) {
			note63_subFormField.setLabel("সাবফর্ম-ছ");
			note63_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Health Care Surcharge");
		ln.add(note63_AmountField);
		ln.add(""); // 2
		ln.add(""); // 3
		ln.add("৬৩"); // 4
		ln.add("স্বাস্থ্য সুরক্ষা সারচার্জ"); // 5
		noteDetailsMap.put(63, ln);

		// Row for note 64
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Environmental Protection Surcharge");
		if (language == 1) {
			t = new Label("পরিবেশ সুরক্ষা সারচার্জ");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 4);

		t = new Label("64");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৬৪");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note64_AccountCodeField, 5);
		row1.appendCellChild(note64_AmountField.getComponent(), 2);
		row1.appendCellChild(note64_subFormField, 2);
		note64_subFormField.setStyle("color:green;font-weight:bold");

		note64_AccountCodeField.setMultiline(true);
		note64_AccountCodeField.setWidth("100%");

		note64_subFormField.setName("64");
		note64_subFormField.addActionListener(this);

		if (language == 1) {
			note64_subFormField.setLabel("সাবফর্ম-ছ");
			note64_subFormField.setStyle("color:green;font-weight:bold;font-size:15px");
		}

		ln = new Vector();
		ln.add("Environmental Protection Surcharge");
		ln.add(note64_AmountField);
		ln.add(""); // 2
		ln.add(""); // 3
		ln.add("৬৪"); // 4
		ln.add("পরিবেশ সুরক্ষা সারচার্জ"); // 5
		noteDetailsMap.put(64, ln);

		// part 10
		row1 = productRows.newRow();
		row1.setStyle("background-color:#d4e6f1;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		t = new Label("Part 10: CLOSING BALANCE");
		t.setStyle("font-weight:bold;color:blue;text-align:center");
		if (language == 1) {
			t = new Label("অংশ-১০: সমাপনী জের (পরবর্তী কর মেয়াদের প্রারম্ভিক জের)");
			t.setStyle("font-weight:bold;color:blue;text-align:center;font-size:15px");
		}
		row1.appendCellChild(t, 15);

		row1 = productRows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		t = new Label("Items");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("আইটেম");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("Note");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("নোট");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("Amount");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("পরিমাণ");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		// data
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Closing Balance (VAT) [58 - (50 + 67) + The refund amount not approved]");
		if (language == 1) {
			t = new Label("সমাপনী জের (মূল্য সংযোজন কর) [৫৮-(৫০+৬৭)+ রিফান্ডের পরিমাণ যা অনুমোদন করা হয়নি]");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("65");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৬৫");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note65_AmountField.getComponent(), 2);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Closing Balance (SD) [59 - (51 + 68) + The refund amount not approved]");
		if (language == 1) {
			t = new Label("সমাপনী জের (সম্পূরক শুল্ক)[৫৯-(৫১+৬৮)+ রিফান্ডের পরিমাণ যা অনুমোদন করা হয়নি]");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("66");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৬৬");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note66_AmountField.getComponent(), 2);

		// part 11
		row1 = productRows.newRow();
		row1.setStyle("background-color:#d4e6f1;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		t = new Label("Part 11: REFUND");
		t.setStyle("font-weight:bold;color:blue;text-align:center");
		if (language == 1) {
			t = new Label("অংশ-১১: ফেরত");
			t.setStyle("font-weight:bold;color:blue;text-align:center;font-size:15px");
		}
		row1.appendCellChild(t, 15);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff;text-align: center;");
		row1.setStyle("font-weight:bold;text-align: center;");
		refundClosingBalanceField.setLabel("I am interested to get refund of my Closing Balance");
		refundClosingBalanceField.setStyle("font-weight:bold");
		if (language == 1) {
			refundClosingBalanceField.setLabel("আমি সমাপনী জেরে উল্লিখিত অর্থ ফেরত গ্রহণে ইচ্ছুক");
			refundClosingBalanceField.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(refundClosingBalanceField, 15);

		row1 = productRows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		t = new Label("Items");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("আইটেম");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("Note");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("নোট");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		t = new Label("Amount");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("পরিমাণ");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		// data
		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff");

		t = new Label("Requested Amount for Refund (VAT)");
		if (language == 1) {
			t = new Label("দাবীকৃত ফেরতের পরিমাণ (ভ্যাট)");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("67");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৬৭");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note67_AmountField.getComponent(), 2);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff");

		t = new Label("Requested Amount for Refund (SD)");
		if (language == 1) {
			t = new Label("দাবীকৃত ফেরতের পরিমাণ (সম্পূরক শুল্ক)	");
			t.setStyle("font-size:15px");
		}
		row1.appendCellChild(t, 9);

		t = new Label("68");
		t.setStyle("text-align: center;");
		if (language == 1) {
			t = new Label("৬৮");
			t.setStyle("text-align: center;font-size:15px");
		}
		row1.appendCellChild(t, 2);

		row1.appendCellChild(note68_AmountField.getComponent(), 2);

		// part 12
		row1 = productRows.newRow();
		row1.setStyle("background-color:#d4e6f1;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		t = new Label("Part 12: DECLARATION");
		t.setStyle("font-weight:bold;color:blue;text-align:center");
		if (language == 1) {
			t = new Label("অংশ-১২: ঘোষণা");
			t.setStyle("font-weight:bold;color:blue;text-align:center;font-size:15px");
		}
		row1.appendCellChild(t, 15);

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff;");

		t = new Label("Name");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("নাম");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(NameField, 13);
		ZKUpdateUtil.setWidth(NameField, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff;");

		t = new Label("Designation");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("পদবী");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(DesignationField, 13);
		ZKUpdateUtil.setWidth(DesignationField, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff;");

		t = new Label("Mobile Number");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("মোবাইল নম্বর");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(MobileNumberField, 13);
		ZKUpdateUtil.setWidth(MobileNumberField, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#f0f8ff;");

		t = new Label("National ID/Passport Number");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("জাতীয় পরিচয়পত্র/পাসপোর্ট নম্বর");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(NID_PassportNoField, 13);
		ZKUpdateUtil.setWidth(NID_PassportNoField, "100%");

		row1 = productRows.newRow();
		// row1.setStyle("background-color:#d7ecff;");

		t = new Label("Email");
		t.setStyle("font-weight:bold");
		if (language == 1) {
			t = new Label("ইমেইল");
			t.setStyle("font-weight:bold;font-size:15px");
		}
		row1.appendCellChild(t, 2);
		row1.appendCellChild(EmailField, 13);
		ZKUpdateUtil.setWidth(EmailField, "100%");

	}

	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();

	private Label periodLabel = new Label("Period");
	private Listbox periodField = new Listbox();
	int C_Period_ID = 0;
	MPeriod pr = null;

	private Label langLabel = new Label("Language");
	private Listbox langField = new Listbox();
	int language = 0;

	private void addFormHeader() {

		Caption caption = new Caption("Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.getChildren().clear();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.appendChild(parameterLayout);
		// grpSelectionPanel.appendChild(caption);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");
		orgLabel.setValue("BIN");
		orgLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		orgField.setValue(AD_Org_ID);

		KeyNamePair[] PeriodKeyNamePair = getPeriod();
		periodField.setRows(1);
		periodField.setMold("select");
		for (int i = 0; i < PeriodKeyNamePair.length; i++) {
			periodField.appendItem(PeriodKeyNamePair[i].getName(), PeriodKeyNamePair[i]);
		}
		periodLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(periodLabel.rightAlign(), 1);
		row1.appendCellChild(periodField, 1);
		periodField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(periodField, "100%");

		langField.setRows(1);
		langField.setMold("select");
		KeyNamePair[] langFieldPair = null;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add(new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "Bangla"));
		list11.add(new KeyNamePair(2, "English"));

		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
		list11.toArray(retValue11);
		langFieldPair = retValue11;
		for (int i = 0; i < langFieldPair.length; i++) {
			langField.appendItem(langFieldPair[i].getName(), langFieldPair[i]);
		}
		langLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(langLabel.rightAlign(), 1);
		row1.appendCellChild(langField, 1);
		langField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(langField, "100%");
		language = 1;
		langField.setValue("Bangla");

		row1.appendCellChild(new Label(), 2);
		// row1.appendCellChild(new Label(), 1);
		//row1.appendCellChild(reCalculateBtn, 2);
		reCalculateBtn.setStyle("font-weight: bold; text-align:center; color: green");
		reCalculateBtn.addActionListener(this);

		// row1.appendCellChild(new Label(), 1);
	}

	private Tab part1Tab_h = new Tab();
	private Tab part2Tab_h = new Tab();
	private Tab part3Tab_h = new Tab();
	private Tab part4Tab_h = new Tab();
	private Tab part5Tab_h = new Tab();
	private Tab part6Tab_h = new Tab();
	private Tab part7Tab_h = new Tab();
	private Tab part8Tab_h = new Tab();
	private Tab part9Tab_h = new Tab();
	private Tab part10Tab_h = new Tab();
	private Tab part11Tab_h = new Tab();
	private Tab part12Tab_h = new Tab();

	private Tabpanel part1Tab = new Tabpanel();
	private Tabpanel part2Tab = new Tabpanel();
	private Tabpanel part3Tab = new Tabpanel();
	private Tabpanel part4Tab = new Tabpanel();
	private Tabpanel part5Tab = new Tabpanel();
	private Tabpanel part6Tab = new Tabpanel();
	private Tabpanel part7Tab = new Tabpanel();
	private Tabpanel part8Tab = new Tabpanel();
	private Tabpanel part9Tab = new Tabpanel();
	private Tabpanel part10Tab = new Tabpanel();
	private Tabpanel part11Tab = new Tabpanel();
	private Tabpanel part12Tab = new Tabpanel();

	private void addTabPanel() {

		part1Tab_h.addEventListener(Events.ON_SELECT, this);
		part1Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 1: TAXPAYER'S INFORMATION").replaceAll("[&]", ""));
		part1Tab_h.setStyle("font-weight:bold");

		part2Tab_h.addEventListener(Events.ON_SELECT, this);
		part2Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 2: RETURN SUBMISSION DATA").replaceAll("[&]", ""));
		part2Tab_h.setStyle("font-weight:bold");

		part3Tab_h.addEventListener(Events.ON_SELECT, this);
		part3Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 3: SUPPLY - OUTPUT TAX").replaceAll("[&]", ""));
		part3Tab_h.setStyle("font-weight:bold");

		part4Tab_h.addEventListener(Events.ON_SELECT, this);
		part4Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 4: PURCHASE - INPUT TAX").replaceAll("[&]", ""));
		part4Tab_h.setStyle("font-weight:bold");

		part5Tab_h.addEventListener(Events.ON_SELECT, this);
		part5Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 5: INCREASING ADJUSTMENTS (VAT)").replaceAll("[&]", ""));
		part5Tab_h.setStyle("font-weight:bold");

		part6Tab_h.addEventListener(Events.ON_SELECT, this);
		part6Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 6: DECREASING ADJUSTMENTS (VAT)").replaceAll("[&]", ""));
		part6Tab_h.setStyle("font-weight:bold");

		part7Tab_h.addEventListener(Events.ON_SELECT, this);
		part7Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 7: NET TAX CALCULATION").replaceAll("[&]", ""));
		part7Tab_h.setStyle("font-weight:bold");

		part8Tab_h.addEventListener(Events.ON_SELECT, this);
		part8Tab_h.setLabel(
				Msg.getMsg(Env.getCtx(), "Part 8: ADJUSTMENT FOR OLD ACCOUNT CURRENT BALANCE").replaceAll("[&]", ""));
		part8Tab_h.setStyle("font-weight:bold");

		part9Tab_h.addEventListener(Events.ON_SELECT, this);
		part9Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 9: ACCOUNTS CODE WISE PAYMENT SCHEDULE (TREASURY DEPOSIT)")
				.replaceAll("[&]", ""));
		part9Tab_h.setStyle("font-weight:bold");

		part10Tab_h.addEventListener(Events.ON_SELECT, this);
		part10Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 10: CLOSING BALANCE").replaceAll("[&]", ""));
		part10Tab_h.setStyle("font-weight:bold");

		part11Tab_h.addEventListener(Events.ON_SELECT, this);
		part11Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 11: REFUND").replaceAll("[&]", ""));
		part11Tab_h.setStyle("font-weight:bold");

		part12Tab_h.addEventListener(Events.ON_SELECT, this);
		part12Tab_h.setLabel(Msg.getMsg(Env.getCtx(), "Part 12: DECLARATION").replaceAll("[&]", ""));
		part12Tab_h.setStyle("font-weight:bold");

		tabs.appendChild(part1Tab_h);
		tabs.appendChild(part2Tab_h);
		tabs.appendChild(part3Tab_h);
		tabs.appendChild(part4Tab_h);
		tabs.appendChild(part5Tab_h);
		tabs.appendChild(part6Tab_h);
		tabs.appendChild(part7Tab_h);
		tabs.appendChild(part8Tab_h);
		tabs.appendChild(part9Tab_h);
		tabs.appendChild(part10Tab_h);
		tabs.appendChild(part11Tab_h);
		tabs.appendChild(part12Tab_h);

		// tabpanels // sequence maintain
		tabpanels.appendChild(part1Tab);
		tabpanels.appendChild(part2Tab);
		tabpanels.appendChild(part3Tab);
		tabpanels.appendChild(part4Tab);
		tabpanels.appendChild(part5Tab);
		tabpanels.appendChild(part6Tab);
		tabpanels.appendChild(part7Tab);
		tabpanels.appendChild(part8Tab);
		tabpanels.appendChild(part9Tab);
		tabpanels.appendChild(part10Tab);
		tabpanels.appendChild(part11Tab);
		tabpanels.appendChild(part12Tab);

	}

	private void addPartPanel() {
		noteDetailsMap.clear();
		addPart1();
		addPart2();
		addPart3();
		addPart4();
		addPart5();
		addPart6();
		addPart7();
		addPart8();
		addPart9();
		addPart10();
		addPart11();
		addPart12();
	}

	private Groupbox grpSelectionPanel1 = new Groupbox();
	private Panel parameterPanel1 = new Panel();
	private Textbox BINField = new Textbox();
	private Textbox TaxpayerNameField = new Textbox();
	private Textbox TaxpayerAddressField = new Textbox();
	private Textbox OwnershipTypeField = new Textbox();
	private Textbox EconomicActivityField = new Textbox();

	private void addPart1() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel1.getChildren().clear();
		Caption c1 = new Caption("TAXPAYER'S INFORMATION");
		grpSelectionPanel1.appendChild(c1);
		grpSelectionPanel1.appendChild(parameterPanel1);
		parameterPanel1.appendChild(parameterLayout);
		part1Tab.appendChild(grpSelectionPanel1);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff;"); // "background-color:#d7ecff;border-style:solid;border-width:thin"

		Label t = new Label("1");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold");

		t = new Label("BIN");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(BINField, 30);
		ZKUpdateUtil.setWidth(BINField, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("2");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold");

		t = new Label("Name of Taxpayer");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");

		row1.appendCellChild(TaxpayerNameField, 30);
		ZKUpdateUtil.setWidth(TaxpayerNameField, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("3");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold");

		t = new Label("Address of Taxpayer");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(TaxpayerAddressField, 30);
		ZKUpdateUtil.setWidth(TaxpayerAddressField, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("4");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold");

		t = new Label("Type of Ownership");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(OwnershipTypeField, 30);
		ZKUpdateUtil.setWidth(OwnershipTypeField, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("5");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold");

		t = new Label("Economic Activity");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(EconomicActivityField, 30);
		ZKUpdateUtil.setWidth(EconomicActivityField, "100%");
	}

	private Groupbox grpSelectionPanel2 = new Groupbox();
	Panel parameterPanel2 = new Panel();
	private Listbox TAXperiodField = new Listbox();
	int taxC_Period_ID = 0;
	private Checkbox MainReturnfield = new Checkbox();
	private Checkbox LateReturnfield = new Checkbox();
	private Checkbox AmendedReturnfield = new Checkbox();
	private Checkbox AlternativeReturnfield = new Checkbox();
	private Checkbox AnyActivitiesfield = new Checkbox();
	private WDateEditor SubmissionDatefield = new WDateEditor();

	private void addPart2() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel2.getChildren().clear();
		Caption c1 = new Caption("RETURN SUBMISSION DATA");
		grpSelectionPanel2.appendChild(c1);
		grpSelectionPanel2.appendChild(parameterPanel2);
		parameterPanel2.appendChild(parameterLayout);
		part2Tab.appendChild(grpSelectionPanel2);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		Label t = new Label("1");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold");

		t = new Label("Tax Period");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		KeyNamePair[] PeriodKeyNamePair = getPeriod();
		TAXperiodField.setRows(1);
		TAXperiodField.setMold("select");
		for (int i = 0; i < PeriodKeyNamePair.length; i++) {
			TAXperiodField.appendItem(PeriodKeyNamePair[i].getName(), PeriodKeyNamePair[i]);
		}
		row1.appendCellChild(TAXperiodField, 30);
		ZKUpdateUtil.setWidth(TAXperiodField, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("2");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold");

		t = new Label("Type of Return");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");

		MainReturnfield.setLabel("Main/Original Return ( Section 64 )");
		row1.appendCellChild(MainReturnfield, 30);
		ZKUpdateUtil.setWidth(MainReturnfield, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");
		t = new Label("");
		row1.appendCellChild(t, 5);
		LateReturnfield.setLabel("Late Return ( Section 65 )");
		row1.appendCellChild(LateReturnfield, 30);
		ZKUpdateUtil.setWidth(LateReturnfield, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");
		t = new Label("");
		row1.appendCellChild(t, 5);
		AmendedReturnfield.setLabel("Amended Return ( Section 66 )");
		row1.appendCellChild(AmendedReturnfield, 30);
		ZKUpdateUtil.setWidth(AmendedReturnfield, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");
		t = new Label("");
		row1.appendCellChild(t, 5);
		AlternativeReturnfield.setLabel("Full or Additional or Alternative Return ( Section 67 )");
		row1.appendCellChild(AlternativeReturnfield, 30);
		ZKUpdateUtil.setWidth(AlternativeReturnfield, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("3");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold");

		t = new Label(
				"Any activities in this Tax Period?\n" + "[If Selected “No” Please Fill Only the relevant Part] ");
		row1.appendCellChild(t, 17);
		t.setStyle("font-weight:bold");

		row1.appendCellChild(AnyActivitiesfield, 17);
		ZKUpdateUtil.setWidth(AnyActivitiesfield, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("4");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold");

		t = new Label("Date of Submission");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");

		row1.appendCellChild(SubmissionDatefield.getComponent(), 30);
		// ZKUpdateUtil.setWidth(SubmissionDatefield.getComponent(), "100%");
	}

	private Groupbox grpSelectionPanel3 = new Groupbox();
	Panel parameterPanel3 = new Panel();
	WNumberEditor note1_valueField = new WNumberEditor();
	WNumberEditor note2_valueField = new WNumberEditor();
	WNumberEditor note3_valueField = new WNumberEditor();
	WNumberEditor note4_valueField = new WNumberEditor();
	WNumberEditor note5_valueField = new WNumberEditor();
	WNumberEditor note6_valueField = new WNumberEditor();
	WNumberEditor note7_valueField = new WNumberEditor();
	WNumberEditor note8_valueField = new WNumberEditor();
	WNumberEditor note9_valueField = new WNumberEditor();

	WNumberEditor note1_SDField = new WNumberEditor();
	WNumberEditor note2_SDField = new WNumberEditor();
	WNumberEditor note3_SDField = new WNumberEditor();
	WNumberEditor note4_SDField = new WNumberEditor();
	WNumberEditor note5_SDField = new WNumberEditor();
	WNumberEditor note6_SDField = new WNumberEditor();
	WNumberEditor note7_SDField = new WNumberEditor();
	WNumberEditor note8_SDField = new WNumberEditor();
	WNumberEditor note9_SDField = new WNumberEditor();

	WNumberEditor note1_VATField = new WNumberEditor();
	WNumberEditor note2_VATField = new WNumberEditor();
	WNumberEditor note3_VATField = new WNumberEditor();
	WNumberEditor note4_VATField = new WNumberEditor();
	WNumberEditor note5_VATField = new WNumberEditor();
	WNumberEditor note6_VATField = new WNumberEditor();
	WNumberEditor note7_VATField = new WNumberEditor();
	WNumberEditor note8_VATField = new WNumberEditor();
	WNumberEditor note9_VATField = new WNumberEditor();

	Button note1_subFormField = new Button("Sub -form (A)");
	Button note2_subFormField = new Button("Sub -form (A)");
	Button note3_subFormField = new Button("Sub -form (A)");
	Button note4_subFormField = new Button("Sub -form (A)");
	Button note5_subFormField = new Button("Sub -form (A)");
	Button note6_subFormField = new Button("Sub -form (B)");
	Button note7_subFormField = new Button("Sub -form (A)");
	Button note8_subFormField = new Button("Sub -form (C)");

	private void addPart3() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel3.getChildren().clear();
		Caption c1 = new Caption("SUPPLY - OUTPUT TAX");
		grpSelectionPanel3.appendChild(c1);
		grpSelectionPanel3.appendChild(parameterPanel3);
		parameterPanel3.appendChild(parameterLayout);
		part3Tab.appendChild(grpSelectionPanel3);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:blue;text-align: center;");

		// header
		Label t = new Label("Nature of Supply");
		row1.appendCellChild(t, 5);
		t.setStyle("font-weight:bold");

		t = new Label("Note");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("Value (a)");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("SD (b)");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("VAT (c)");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		// data
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Zero Rated Goods/Service");
		row1.appendCellChild(t, 3);

		t = new Label("Direct Export");
		row1.appendCellChild(t, 2);

		t = new Label("1");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note1_valueField.getComponent(), 2);
		row1.appendCellChild(note1_SDField.getComponent(), 2);
		row1.appendCellChild(note1_VATField.getComponent(), 2);
		row1.appendCellChild(note1_subFormField, 2);
		note1_subFormField.setStyle("color:green;font-weight:bold");
		note1_subFormField.setName("1");
		note1_subFormField.addActionListener(this);

		Vector ln = new Vector();
		ln.add("Zero Rated Goods/Service_Direct Export");
		ln.add(note1_valueField);
		ln.add(note1_VATField);
		ln.add(note1_SDField);
		noteDetailsMap.put(1, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("Deemed Export");
		row1.appendCellChild(t, 2);

		t = new Label("2");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note2_valueField.getComponent(), 2);
		row1.appendCellChild(note2_SDField.getComponent(), 2);
		row1.appendCellChild(note2_VATField.getComponent(), 2);
		row1.appendCellChild(note2_subFormField, 2);
		note2_subFormField.setStyle("color:green;font-weight:bold");
		note2_subFormField.setName("2");
		note2_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Zero Rated Goods/Service_Deemed Export");
		ln.add(note2_valueField);
		ln.add(note2_VATField);
		ln.add(note2_SDField);
		noteDetailsMap.put(2, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Exempted Goods/Service");
		row1.appendCellChild(t, 5);

		t = new Label("3");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note3_valueField.getComponent(), 2);
		row1.appendCellChild(note3_SDField.getComponent(), 2);
		row1.appendCellChild(note3_VATField.getComponent(), 2);
		row1.appendCellChild(note3_subFormField, 2);
		note3_subFormField.setStyle("color:green;font-weight:bold");
		note3_subFormField.setName("3");
		note3_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Exempted Goods/Service");
		ln.add(note3_valueField);
		ln.add(note3_VATField);
		ln.add(note3_SDField);
		noteDetailsMap.put(3, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Standard Rated Goods/Service");
		row1.appendCellChild(t, 5);

		t = new Label("4");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note4_valueField.getComponent(), 2);
		row1.appendCellChild(note4_SDField.getComponent(), 2);
		row1.appendCellChild(note4_VATField.getComponent(), 2);
		row1.appendCellChild(note4_subFormField, 2);
		note4_subFormField.setStyle("color:green;font-weight:bold");
		note4_subFormField.setName("4");
		note4_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Standard Rated Goods/Service");
		ln.add(note4_valueField);
		ln.add(note4_VATField);
		ln.add(note4_SDField);
		noteDetailsMap.put(4, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Goods Based on MRP");
		row1.appendCellChild(t, 5);

		t = new Label("5");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note5_valueField.getComponent(), 2);
		row1.appendCellChild(note5_SDField.getComponent(), 2);
		row1.appendCellChild(note5_VATField.getComponent(), 2);
		row1.appendCellChild(note5_subFormField, 2);
		note5_subFormField.setStyle("color:green;font-weight:bold");
		note5_subFormField.setName("5");
		note5_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Goods Based on MRP");
		ln.add(note5_valueField);
		ln.add(note5_VATField);
		ln.add(note5_SDField);
		noteDetailsMap.put(5, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Goods/Service Based on Specific VAT");
		row1.appendCellChild(t, 5);

		t = new Label("6");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note6_valueField.getComponent(), 2);
		row1.appendCellChild(note6_SDField.getComponent(), 2);
		row1.appendCellChild(note6_VATField.getComponent(), 2);
		row1.appendCellChild(note6_subFormField, 2);
		note6_subFormField.setStyle("color:green;font-weight:bold");
		note6_subFormField.setName("6");
		note6_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Goods/Service Based on Specific VAT");
		ln.add(note6_valueField);
		ln.add(note6_VATField);
		ln.add(note6_SDField);
		noteDetailsMap.put(6, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Goods/Service Other than Standard Rate");
		row1.appendCellChild(t, 5);

		t = new Label("7");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note7_valueField.getComponent(), 2);
		row1.appendCellChild(note7_SDField.getComponent(), 2);
		row1.appendCellChild(note7_VATField.getComponent(), 2);
		row1.appendCellChild(note7_subFormField, 2);
		note7_subFormField.setStyle("color:green;font-weight:bold");
		note7_subFormField.setName("7");
		note7_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Goods/Service Other than Standard Rate");
		ln.add(note7_valueField);
		ln.add(note7_VATField);
		ln.add(note7_SDField);
		noteDetailsMap.put(7, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Retail/Wholesale/Trade Based Supply");
		row1.appendCellChild(t, 5);

		t = new Label("8");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note8_valueField.getComponent(), 2);
		row1.appendCellChild(note8_SDField.getComponent(), 2);
		row1.appendCellChild(note8_VATField.getComponent(), 2);
		row1.appendCellChild(note8_subFormField, 2);
		note8_subFormField.setStyle("color:green;font-weight:bold");
		note8_subFormField.setName("8");
		note8_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Retail/Wholesale/Trade Based Supply");
		ln.add(note8_valueField);
		ln.add(note8_VATField);
		ln.add(note8_SDField);
		noteDetailsMap.put(8, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Total Sales Value & Total Payable Taxes");
		row1.appendCellChild(t, 5);
		t.setStyle("font-weight:bold");

		t = new Label("9");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note9_valueField.getComponent(), 2);
		row1.appendCellChild(note9_SDField.getComponent(), 2);
		row1.appendCellChild(note9_VATField.getComponent(), 2);
		t = new Label("");
		row1.appendCellChild(t, 2);

		ln = new Vector();
		ln.add("Total Sales Value & Total Payable Taxes");
		ln.add(note9_valueField);
		ln.add(note9_VATField);
		ln.add(note9_SDField);
		noteDetailsMap.put(9, ln);
	}

	private Groupbox grpSelectionPanel4 = new Groupbox();
	Panel parameterPanel4 = new Panel();
	WNumberEditor note10_valueField = new WNumberEditor();
	WNumberEditor note11_valueField = new WNumberEditor();
	WNumberEditor note12_valueField = new WNumberEditor();
	WNumberEditor note13_valueField = new WNumberEditor();
	WNumberEditor note14_valueField = new WNumberEditor();
	WNumberEditor note15_valueField = new WNumberEditor();
	WNumberEditor note16_valueField = new WNumberEditor();
	WNumberEditor note17_valueField = new WNumberEditor();
	WNumberEditor note18_valueField = new WNumberEditor();
	WNumberEditor note19_valueField = new WNumberEditor();
	WNumberEditor note20_valueField = new WNumberEditor();
	WNumberEditor note21_valueField = new WNumberEditor();
	WNumberEditor note22_valueField = new WNumberEditor();
	WNumberEditor note23_valueField = new WNumberEditor();

	WNumberEditor note10_VATField = new WNumberEditor();
	WNumberEditor note11_VATField = new WNumberEditor();
	WNumberEditor note12_VATField = new WNumberEditor();
	WNumberEditor note13_VATField = new WNumberEditor();
	WNumberEditor note14_VATField = new WNumberEditor();
	WNumberEditor note15_VATField = new WNumberEditor();
	WNumberEditor note16_VATField = new WNumberEditor();
	WNumberEditor note17_VATField = new WNumberEditor();
	WNumberEditor note18_VATField = new WNumberEditor();
	WNumberEditor note19_VATField = new WNumberEditor();
	WNumberEditor note20_VATField = new WNumberEditor();
	WNumberEditor note21_VATField = new WNumberEditor();
	WNumberEditor note22_VATField = new WNumberEditor();
	WNumberEditor note23_VATField = new WNumberEditor();

	Button note10_subFormField = new Button("Sub-form (A)");
	Button note11_subFormField = new Button("Sub-form (A)");
	Button note12_subFormField = new Button("Sub-form (A)");
	Button note13_subFormField = new Button("Sub-form (A)");
	Button note14_subFormField = new Button("Sub-form (A)");
	Button note15_subFormField = new Button("Sub-form (A)");
	Button note16_subFormField = new Button("Sub-form (A)");
	Button note17_subFormField = new Button("Sub-form (A)");
	Button note18_subFormField = new Button("Sub-form (C)");
	Button note19_subFormField = new Button("Sub-form (A)");
	Button note20_subFormField = new Button("Sub-form (A)");
	Button note21_subFormField = new Button("Sub-form (A)");
	Button note22_subFormField = new Button("Sub-form (A)");
	Button note23_subFormField = new Button("Sub-form (A)");

	private void addPart4() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel4.getChildren().clear();
		Caption c1 = new Caption("PURCHASE - INPUT TAX");
		grpSelectionPanel4.appendChild(c1);

		Panel HeaderPanel = new Panel();
		Grid entryPanelLayout = new Grid();
		Rows productRows1 = entryPanelLayout.newRows();
		Row productColRow1 = null;
		HeaderPanel.appendChild(entryPanelLayout);
		HeaderPanel.setStyle("height:32px;width:99.5%;top: 0%");
		grpSelectionPanel4.appendChild(HeaderPanel);

		grpSelectionPanel4.appendChild(parameterPanel4);
		parameterPanel4.appendChild(parameterLayout);
		part4Tab.appendChild(grpSelectionPanel4);

		grpSelectionPanel4.setStyle("height:20%; width:100%;overflow:auto");
		parameterPanel4.setStyle("height:63%; width:100%; overflow:auto");

		rows = parameterLayout.newRows();

		productColRow1 = productRows1.newRow();
		productColRow1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		Label t = new Label("Nature of Purchase");
		productColRow1.appendCellChild(t, 5);
		t.setStyle("font-weight:bold");

		t = new Label("Note");
		productColRow1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("Value (a)");
		productColRow1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("VAT (b)");
		productColRow1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("");
		productColRow1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		// data
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Zero Rated Goods/Service");
		row1.appendCellChild(t, 3);

		t = new Label("Local Purchase");
		row1.appendCellChild(t, 2);

		t = new Label("10");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note10_valueField.getComponent(), 2);
		row1.appendCellChild(note10_VATField.getComponent(), 2);
		row1.appendCellChild(note10_subFormField, 2);
		note10_subFormField.setStyle("color:green;font-weight:bold");
		note10_subFormField.setName("10");
		note10_subFormField.addActionListener(this);

		Vector ln = new Vector();
		ln.add("Zero Rated Goods/Service_Local Purchase");
		ln.add(note10_valueField);
		ln.add(note10_VATField);
		noteDetailsMap.put(10, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("Import");
		row1.appendCellChild(t, 2);

		t = new Label("11");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note11_valueField.getComponent(), 2);
		row1.appendCellChild(note11_VATField.getComponent(), 2);
		row1.appendCellChild(note11_subFormField, 2);
		note11_subFormField.setStyle("color:green;font-weight:bold");
		note11_subFormField.setName("11");
		note11_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Zero Rated Goods/Service_Import");
		ln.add(note11_valueField);
		ln.add(note11_VATField);
		noteDetailsMap.put(11, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Exempted Goods/Service");
		row1.appendCellChild(t, 3);

		t = new Label("Local Purchase");
		row1.appendCellChild(t, 2);

		t = new Label("12");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note12_valueField.getComponent(), 2);
		row1.appendCellChild(note12_VATField.getComponent(), 2);
		row1.appendCellChild(note12_subFormField, 2);
		note12_subFormField.setStyle("color:green;font-weight:bold");
		note12_subFormField.setName("12");
		note12_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Exempted Goods/Service_Local Purchase");
		ln.add(note12_valueField);
		ln.add(note12_VATField);
		noteDetailsMap.put(12, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("Import");
		row1.appendCellChild(t, 2);

		t = new Label("13");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note13_valueField.getComponent(), 2);
		row1.appendCellChild(note13_VATField.getComponent(), 2);
		row1.appendCellChild(note13_subFormField, 2);
		note13_subFormField.setStyle("color:green;font-weight:bold");
		note13_subFormField.setName("13");
		note13_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Exempted Goods/Service_Import");
		ln.add(note13_valueField);
		ln.add(note13_VATField);
		noteDetailsMap.put(13, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Standard Rated Goods/Service");
		row1.appendCellChild(t, 3);

		t = new Label("Local Purchase");
		row1.appendCellChild(t, 2);

		t = new Label("14");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note14_valueField.getComponent(), 2);
		row1.appendCellChild(note14_VATField.getComponent(), 2);
		row1.appendCellChild(note14_subFormField, 2);
		note14_subFormField.setStyle("color:green;font-weight:bold");
		note14_subFormField.setName("14");
		note14_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Standard Rated Goods/Service_Local Purchase");
		ln.add(note14_valueField);
		ln.add(note14_VATField);
		noteDetailsMap.put(14, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("Import");
		row1.appendCellChild(t, 2);

		t = new Label("15");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note15_valueField.getComponent(), 2);
		row1.appendCellChild(note15_VATField.getComponent(), 2);
		row1.appendCellChild(note15_subFormField, 2);
		note15_subFormField.setStyle("color:green;font-weight:bold");
		note15_subFormField.setName("15");
		note15_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Standard Rated Goods/Service_Import");
		ln.add(note15_valueField);
		ln.add(note15_VATField);
		noteDetailsMap.put(15, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Goods/Service Other than Standard Rate");
		row1.appendCellChild(t, 3);

		t = new Label("Local Purchase");
		row1.appendCellChild(t, 2);

		t = new Label("16");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note16_valueField.getComponent(), 2);
		row1.appendCellChild(note16_VATField.getComponent(), 2);
		row1.appendCellChild(note16_subFormField, 2);
		note16_subFormField.setStyle("color:green;font-weight:bold");
		note16_subFormField.setName("16");
		note16_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Goods/Service Other than Standard Rate_Local Purchase");
		ln.add(note16_valueField);
		ln.add(note16_VATField);
		noteDetailsMap.put(16, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("Import");
		row1.appendCellChild(t, 2);

		t = new Label("17");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note17_valueField.getComponent(), 2);
		row1.appendCellChild(note17_VATField.getComponent(), 2);
		row1.appendCellChild(note17_subFormField, 2);
		note17_subFormField.setStyle("color:green;font-weight:bold");
		note17_subFormField.setName("17");
		note17_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Goods/Service Other than Standard Rate_Import");
		ln.add(note17_valueField);
		ln.add(note17_VATField);
		noteDetailsMap.put(17, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Goods/Service Based on Specific VAT");
		row1.appendCellChild(t, 3);

		t = new Label("Local Purchase");
		row1.appendCellChild(t, 2);

		t = new Label("18");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note18_valueField.getComponent(), 2);
		row1.appendCellChild(note18_VATField.getComponent(), 2);
		row1.appendCellChild(note18_subFormField, 2);
		note18_subFormField.setStyle("color:green;font-weight:bold");
		note18_subFormField.setName("18");
		note18_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Goods/Service Based on Specific VAT_Local Purchase");
		ln.add(note18_valueField);
		ln.add(note18_VATField);
		noteDetailsMap.put(18, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Goods/Service Not Admissible for Credit (Local Purchase)");
		row1.appendCellChild(t, 3);

		t = new Label("From Turnover Tax Units");
		row1.appendCellChild(t, 2);

		t = new Label("19");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note19_valueField.getComponent(), 2);
		row1.appendCellChild(note19_VATField.getComponent(), 2);
		row1.appendCellChild(note19_subFormField, 2);
		note19_subFormField.setStyle("color:green;font-weight:bold");
		note19_subFormField.setName("19");
		note19_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Goods/Service Not Admissible for Credit (Local Purchase)_From Turnover Tax Units");
		ln.add(note19_valueField);
		ln.add(note19_VATField);
		noteDetailsMap.put(19, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("From Unregistered Entities");
		row1.appendCellChild(t, 2);

		t = new Label("20");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note20_valueField.getComponent(), 2);
		row1.appendCellChild(note20_VATField.getComponent(), 2);
		row1.appendCellChild(note20_subFormField, 2);
		note20_subFormField.setStyle("color:green;font-weight:bold");
		note20_subFormField.setName("20");
		note20_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Goods/Service Not Admissible for Credit (Local Purchase)_From Unregistered Entities");
		ln.add(note20_valueField);
		ln.add(note20_VATField);
		noteDetailsMap.put(20, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Goods/Service Not Admissible for Credit (Taxpayers who sell only Exempted / "
				+ "Specific VAT and Goods/Service Other than Standard Rate/Credit not taken within stipulated time)");
		row1.appendCellChild(t, 3);

		t = new Label("Local Purchase");
		row1.appendCellChild(t, 2);

		t = new Label("21");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note21_valueField.getComponent(), 2);
		row1.appendCellChild(note21_VATField.getComponent(), 2);
		row1.appendCellChild(note21_subFormField, 2);
		note21_subFormField.setStyle("color:green;font-weight:bold");
		note21_subFormField.setName("21");
		note21_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Goods/Service Not Admissible for Credit (Taxpayers who sell only Exempted / "
				+ "Specific VAT and Goods/Service Other than Standard Rate/Credit not taken within stipulated time)_Local Purchase");
		ln.add(note21_valueField);
		ln.add(note21_VATField);
		noteDetailsMap.put(21, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("");
		row1.appendCellChild(t, 3);

		t = new Label("Import");
		row1.appendCellChild(t, 2);

		t = new Label("22");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note22_valueField.getComponent(), 2);
		row1.appendCellChild(note22_VATField.getComponent(), 2);
		row1.appendCellChild(note22_subFormField, 2);
		note22_subFormField.setStyle("color:green;font-weight:bold");
		note22_subFormField.setName("22");
		note22_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Goods/Service Not Admissible for Credit (Taxpayers who sell only Exempted / "
				+ "Specific VAT and Goods/Service Other than Standard Rate/Credit not taken within stipulated time)_Import");
		ln.add(note22_valueField);
		ln.add(note22_VATField);
		noteDetailsMap.put(22, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Total Input Tax Credit");
		row1.appendCellChild(t, 5);
		t.setStyle("font-weight:bold");

		t = new Label("23");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note23_valueField.getComponent(), 2);
		row1.appendCellChild(note23_VATField.getComponent(), 2);
		row1.appendCellChild(new Label(""), 2);

		ln = new Vector();
		ln.add("Total Input Tax Credit");
		ln.add(note23_valueField);
		ln.add(note23_VATField);
		noteDetailsMap.put(23, ln);

	}

	private Groupbox grpSelectionPanel5 = new Groupbox();
	Panel parameterPanel5 = new Panel();

	WNumberEditor note24_VATField = new WNumberEditor();
	WNumberEditor note25_VATField = new WNumberEditor();
	WNumberEditor note26_VATField = new WNumberEditor();
	WNumberEditor note27_VATField = new WNumberEditor();
	WNumberEditor note28_VATField = new WNumberEditor();

	Button note24_subFormField = new Button("Sub-form (D)");

	private void addPart5() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel5.getChildren().clear();
		Caption c1 = new Caption("INCREASING ADJUSTMENTS (VAT)");
		grpSelectionPanel5.appendChild(c1);

		grpSelectionPanel5.appendChild(parameterPanel5);
		parameterPanel5.appendChild(parameterLayout);
		part5Tab.appendChild(grpSelectionPanel5);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		Label t = new Label("Adjustment Details");
		row1.appendCellChild(t, 6);
		t.setStyle("font-weight:bold");

		t = new Label("Note");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("VAT Amount");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		// data
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Due to VAT Deducted at Source by the supply receiver");
		row1.appendCellChild(t, 6);

		t = new Label("24");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note24_VATField.getComponent(), 2);
		row1.appendCellChild(note24_subFormField, 2);
		note24_subFormField.setStyle("color:green;font-weight:bold");
		note24_subFormField.setName("24");
		note24_subFormField.addActionListener(this);

		Vector ln = new Vector();
		ln.add("Due to VAT Deducted at Source by the supply receiver");
		ln.add(note24_VATField);
		noteDetailsMap.put(24, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Payment Not Made Through Banking Channel");
		row1.appendCellChild(t, 6);

		t = new Label("25");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note25_VATField.getComponent(), 4);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Issuance of Debit Note");
		row1.appendCellChild(t, 6);

		t = new Label("26");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note26_VATField.getComponent(), 4);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Any Other Adjustments (please specify below)");
		row1.appendCellChild(t, 6);

		t = new Label("27");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note27_VATField.getComponent(), 4);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Total Increasing Adjustment");
		row1.appendCellChild(t, 6);
		t.setStyle("font-weight:bold");

		t = new Label("28");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note28_VATField.getComponent(), 4);

	}

	private Groupbox grpSelectionPanel6 = new Groupbox();
	Panel parameterPanel6 = new Panel();

	WNumberEditor note29_VATField = new WNumberEditor();
	WNumberEditor note30_VATField = new WNumberEditor();
	WNumberEditor note31_VATField = new WNumberEditor();
	WNumberEditor note32_VATField = new WNumberEditor();
	WNumberEditor note33_VATField = new WNumberEditor();

	Button note29_subFormField = new Button("Sub-form (E)");
	Button note30_subFormField = new Button("Sub-form (F)");

	private void addPart6() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel6.getChildren().clear();
		Caption c1 = new Caption("DECREASING ADJUSTMENTS (VAT)");
		grpSelectionPanel6.appendChild(c1);

		grpSelectionPanel6.appendChild(parameterPanel6);
		parameterPanel6.appendChild(parameterLayout);
		part6Tab.appendChild(grpSelectionPanel6);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		Label t = new Label("Adjustment Details");
		row1.appendCellChild(t, 6);
		t.setStyle("font-weight:bold");

		t = new Label("Note");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("VAT Amount");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		// data
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Due to VAT Deducted at Source from the supplies delivered");
		row1.appendCellChild(t, 6);

		t = new Label("29");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note29_VATField.getComponent(), 2);
		row1.appendCellChild(note29_subFormField, 2);
		note29_subFormField.setStyle("color:green;font-weight:bold");

		note29_subFormField.setName("29");
		note29_subFormField.addActionListener(this);

		Vector ln = new Vector();
		ln.add("Due to VAT Deducted at Source from the supplies delivered");
		ln.add(note29_VATField);
		noteDetailsMap.put(29, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Advance Tax Paid at Import Stage");
		row1.appendCellChild(t, 6);

		t = new Label("30");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note30_VATField.getComponent(), 2);
		row1.appendCellChild(note30_subFormField, 2);
		note30_subFormField.setStyle("color:green;font-weight:bold");

		note30_subFormField.setName("30");
		note30_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Advance Tax Paid at Import Stage");
		ln.add(note30_VATField);
		noteDetailsMap.put(30, ln);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Issuance of Credit Note");
		row1.appendCellChild(t, 6);

		t = new Label("31");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note31_VATField.getComponent(), 4);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Any Other Adjustments (please specify below)");
		row1.appendCellChild(t, 6);

		t = new Label("32");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note32_VATField.getComponent(), 4);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Total Decreasing Adjustment");
		row1.appendCellChild(t, 6);
		t.setStyle("font-weight:bold");

		t = new Label("33");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note33_VATField.getComponent(), 4);

	}

	private Groupbox grpSelectionPanel7 = new Groupbox();
	Panel parameterPanel7 = new Panel();

	WNumberEditor note34_AmountField = new WNumberEditor();
	WNumberEditor note35_AmountField = new WNumberEditor();
	WNumberEditor note36_AmountField = new WNumberEditor();
	WNumberEditor note37_AmountField = new WNumberEditor();
	WNumberEditor note38_AmountField = new WNumberEditor();
	WNumberEditor note39_AmountField = new WNumberEditor();
	WNumberEditor note40_AmountField = new WNumberEditor();
	WNumberEditor note41_AmountField = new WNumberEditor();
	WNumberEditor note42_AmountField = new WNumberEditor();
	WNumberEditor note43_AmountField = new WNumberEditor();
	WNumberEditor note44_AmountField = new WNumberEditor();
	WNumberEditor note45_AmountField = new WNumberEditor();
	WNumberEditor note46_AmountField = new WNumberEditor();
	WNumberEditor note47_AmountField = new WNumberEditor();
	WNumberEditor note48_AmountField = new WNumberEditor();
	WNumberEditor note49_AmountField = new WNumberEditor();
	WNumberEditor note50_AmountField = new WNumberEditor();
	WNumberEditor note51_AmountField = new WNumberEditor();
	WNumberEditor note52_AmountField = new WNumberEditor();
	WNumberEditor note53_AmountField = new WNumberEditor();

	private void addPart7() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel7.getChildren().clear();
		Caption c1 = new Caption("NET TAX CALCULATION");
		grpSelectionPanel7.appendChild(c1);

		Panel HeaderPanel = new Panel();
		Grid entryPanelLayout = new Grid();
		Rows productRows1 = entryPanelLayout.newRows();
		Row productColRow1 = null;
		HeaderPanel.appendChild(entryPanelLayout);
		HeaderPanel.setStyle("height:32px;width:99.5%;top: 0%");
		grpSelectionPanel7.appendChild(HeaderPanel);

		grpSelectionPanel7.appendChild(parameterPanel7);
		parameterPanel7.appendChild(parameterLayout);
		part7Tab.appendChild(grpSelectionPanel7);

		grpSelectionPanel7.setStyle("height:20%; width:100%;overflow:auto");
		parameterPanel7.setStyle("height:53%; width:100%; overflow:auto");

		rows = parameterLayout.newRows();

		productColRow1 = productRows1.newRow();
		productColRow1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		Label t = new Label("Items");
		productColRow1.appendCellChild(t, 6);
		t.setStyle("font-weight:bold");

		t = new Label("Note");
		productColRow1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("Amount");
		productColRow1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		// data
		// Row for note 34
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Net Payable VAT for the Tax Period (Section- 45) ( 9C-23B+28-33)");
		row1.appendCellChild(t, 6);

		t = new Label("34");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note34_AmountField.getComponent(), 2);

		// Row for note 35
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label(
				"Net Payable VAT for the Tax Period after Adjustment with Closing Balance and balance of form 18.6 [34-(52+56)]");
		row1.appendCellChild(t, 6);

		t = new Label("35");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note35_AmountField.getComponent(), 2);

		// Row for note 36
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label(
				"Net Payable Supplementary Duty for the Tax Period (Before adjustment with Closing Balance) [9B+38-(39+40)]");
		row1.appendCellChild(t, 6);

		t = new Label("36");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note36_AmountField.getComponent(), 2);

		// Row for note 37
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label(
				"Net Payable Supplementary Duty for the Tax Period after Adjusted with Closing Balance and balance of form 18.6 [36-(53+57)]");
		row1.appendCellChild(t, 6);

		t = new Label("37");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note37_AmountField.getComponent(), 2);

		// Row for note 38
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Supplementary Duty Against Issuance of Debit Note");
		row1.appendCellChild(t, 6);

		t = new Label("38");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note38_AmountField.getComponent(), 2);

		// Row for note 39
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Supplementary Duty Against Issuance of Credit Note");
		row1.appendCellChild(t, 6);

		t = new Label("39");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note39_AmountField.getComponent(), 2);

		// Row for note 40
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Supplementary Duty Paid on Inputs Against Exports");
		row1.appendCellChild(t, 6);

		t = new Label("40");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note40_AmountField.getComponent(), 2);

		// Row for note 41
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Interest on Overdue VAT (Based on note 35)");
		row1.appendCellChild(t, 6);

		t = new Label("41");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note41_AmountField.getComponent(), 2);

		// Row for note 42
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Interest on Overdue SD (Based on note 37)");
		row1.appendCellChild(t, 6);

		t = new Label("42");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note42_AmountField.getComponent(), 2);

		// Row for note 43
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Fine/Penalty for Non-submission of Return");
		row1.appendCellChild(t, 6);

		t = new Label("43");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note43_AmountField.getComponent(), 2);

		// Row for note 44
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Other Fine/Penalty/Interest");
		row1.appendCellChild(t, 6);

		t = new Label("44");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note44_AmountField.getComponent(), 2);

		// Row for note 45
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Payable Excise Duty");
		row1.appendCellChild(t, 6);

		t = new Label("45");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note45_AmountField.getComponent(), 2);

		// Row for note 46
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Payable Development Surcharge");
		row1.appendCellChild(t, 6);

		t = new Label("46");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note46_AmountField.getComponent(), 2);

		// Row for note 47
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Payable ICT Development Surcharge");
		row1.appendCellChild(t, 6);

		t = new Label("47");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note47_AmountField.getComponent(), 2);

		// Row for note 48
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Payable Health Care Surcharge");
		row1.appendCellChild(t, 6);

		t = new Label("48");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note48_AmountField.getComponent(), 2);

		// Row for note 49
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Payable Environmental Protection Surcharge");
		row1.appendCellChild(t, 6);

		t = new Label("49");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note49_AmountField.getComponent(), 2);

		// Row for note 50
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Net payable VAT for treasury deposit (35+41+43+44)");
		row1.appendCellChild(t, 6);

		t = new Label("50");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note50_AmountField.getComponent(), 2);

		// Row for note 51
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Net payable SD for treasury deposit (37+42)");
		row1.appendCellChild(t, 6);

		t = new Label("51");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note51_AmountField.getComponent(), 2);

		// Row for note 52
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Closing Balance of Last Tax Period (VAT)");
		row1.appendCellChild(t, 6);

		t = new Label("52");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note52_AmountField.getComponent(), 2);

		// Row for note 53
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Closing Balance of Last Tax Period (SD)");
		row1.appendCellChild(t, 6);

		t = new Label("53");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note53_AmountField.getComponent(), 2);

	}

	private Groupbox grpSelectionPanel8 = new Groupbox();
	Panel parameterPanel8 = new Panel();

	WNumberEditor note54_AmountField = new WNumberEditor();
	WNumberEditor note55_AmountField = new WNumberEditor();
	WNumberEditor note56_AmountField = new WNumberEditor();
	WNumberEditor note57_AmountField = new WNumberEditor();

	private void addPart8() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel8.getChildren().clear();
		Caption c1 = new Caption("ADJUSTMENT FOR OLD ACCOUNT CURRENT BALANCE");
		grpSelectionPanel8.appendChild(c1);

		grpSelectionPanel8.appendChild(parameterPanel8);
		parameterPanel8.appendChild(parameterLayout);
		part8Tab.appendChild(grpSelectionPanel8);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		Label t = new Label("Items");
		row1.appendCellChild(t, 6);
		t.setStyle("font-weight:bold");

		t = new Label("Note");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("Amount");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		// data
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Remaining Balance (VAT) from Mushak-18.6, [ Rule 118(5)]");
		row1.appendCellChild(t, 6);

		t = new Label("54");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note54_AmountField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Remaining Balance (SD) from Mushak-18.6, [ Rule 118(5)]");
		row1.appendCellChild(t, 6);

		t = new Label("55");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note55_AmountField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Decreasing Adjustment for Note 54 (up to 10% of Note 34)");
		row1.appendCellChild(t, 6);

		t = new Label("56");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note56_AmountField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Decreasing Adjustment for Note 55 (up to 10% of Note 36)");
		row1.appendCellChild(t, 6);

		t = new Label("57");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note57_AmountField.getComponent(), 2);
	}

	private Groupbox grpSelectionPanel9 = new Groupbox();
	Panel parameterPanel9 = new Panel();

	Textbox note58_AccountCodeField = new Textbox();
	Textbox note59_AccountCodeField = new Textbox();
	Textbox note60_AccountCodeField = new Textbox();
	Textbox note61_AccountCodeField = new Textbox();
	Textbox note62_AccountCodeField = new Textbox();
	Textbox note63_AccountCodeField = new Textbox();
	Textbox note64_AccountCodeField = new Textbox();

	WNumberEditor note58_AmountField = new WNumberEditor();
	WNumberEditor note59_AmountField = new WNumberEditor();
	WNumberEditor note60_AmountField = new WNumberEditor();
	WNumberEditor note61_AmountField = new WNumberEditor();
	WNumberEditor note62_AmountField = new WNumberEditor();
	WNumberEditor note63_AmountField = new WNumberEditor();
	WNumberEditor note64_AmountField = new WNumberEditor();

	Button note58_subFormField = new Button("Sub-form (G)");
	Button note59_subFormField = new Button("Sub-form (G)");
	Button note60_subFormField = new Button("Sub-form (G)");
	Button note61_subFormField = new Button("Sub-form (G)");
	Button note62_subFormField = new Button("Sub-form (G)");
	Button note63_subFormField = new Button("Sub-form (G)");
	Button note64_subFormField = new Button("Sub-form (G)");

	private void addPart9() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel9.getChildren().clear();
		Caption c1 = new Caption("ACCOUNTS CODE WISE PAYMENT SCHEDULE (TREASURY DEPOSIT)");
		grpSelectionPanel9.appendChild(c1);

		grpSelectionPanel9.appendChild(parameterPanel9);
		parameterPanel9.appendChild(parameterLayout);
		part9Tab.appendChild(grpSelectionPanel9);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		Label t = new Label("Items");
		row1.appendCellChild(t, 6);
		t.setStyle("font-weight:bold");

		t = new Label("Note");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("Account Code");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");

		t = new Label("Amount");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("");
		row1.appendCellChild(t, 2);

		// data

		// Row for note 58
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("VAT Deposit for the Current Tax Period");
		row1.appendCellChild(t, 6);

		t = new Label("58");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note58_AccountCodeField, 4);
		row1.appendCellChild(note58_AmountField.getComponent(), 2);
		row1.appendCellChild(note58_subFormField, 2);
		note58_subFormField.setStyle("color:green;font-weight:bold");

		note58_AccountCodeField.setMultiline(true);
		note58_AccountCodeField.setWidth("100%");

		note58_subFormField.setName("58");
		note58_subFormField.addActionListener(this);

		Vector ln = new Vector();
		ln.add("VAT Deposit for the Current Tax Period");
		ln.add(note58_AmountField);
		noteDetailsMap.put(58, ln);

		// Row for note 59
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("SD Deposit for the Current Tax Period");
		row1.appendCellChild(t, 6);

		t = new Label("59");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note59_AccountCodeField, 4);
		row1.appendCellChild(note59_AmountField.getComponent(), 2);
		row1.appendCellChild(note59_subFormField, 2);
		note59_subFormField.setStyle("color:green;font-weight:bold");

		note59_AccountCodeField.setMultiline(true);
		note59_AccountCodeField.setWidth("100%");

		note59_subFormField.setName("59");
		note59_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("SD Deposit for the Current Tax Period");
		ln.add(note59_AmountField);
		noteDetailsMap.put(59, ln);

		// Row for note 60
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Excise Duty");
		row1.appendCellChild(t, 6);

		t = new Label("60");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note60_AccountCodeField, 4);
		row1.appendCellChild(note60_AmountField.getComponent(), 2);
		row1.appendCellChild(note60_subFormField, 2);
		note60_subFormField.setStyle("color:green;font-weight:bold");

		note60_AccountCodeField.setMultiline(true);
		note60_AccountCodeField.setWidth("100%");

		note60_subFormField.setName("60");
		note60_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Excise Duty");
		ln.add(note60_AmountField);
		noteDetailsMap.put(60, ln);

		// Row for note 61
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Development Surcharge");
		row1.appendCellChild(t, 6);

		t = new Label("61");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note61_AccountCodeField, 4);
		row1.appendCellChild(note61_AmountField.getComponent(), 2);
		row1.appendCellChild(note61_subFormField, 2);
		note61_subFormField.setStyle("color:green;font-weight:bold");

		note61_AccountCodeField.setMultiline(true);
		note61_AccountCodeField.setWidth("100%");

		note61_subFormField.setName("61");
		note61_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Development Surcharge");
		ln.add(note61_AmountField);
		noteDetailsMap.put(61, ln);

		// Row for note 62
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("ICT Development Surcharge");
		row1.appendCellChild(t, 6);

		t = new Label("62");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note62_AccountCodeField, 4);
		row1.appendCellChild(note62_AmountField.getComponent(), 2);
		row1.appendCellChild(note62_subFormField, 2);
		note62_subFormField.setStyle("color:green;font-weight:bold");

		note62_AccountCodeField.setMultiline(true);
		note62_AccountCodeField.setWidth("100%");

		note62_subFormField.setName("62");
		note62_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("ICT Development Surcharge");
		ln.add(note62_AmountField);
		noteDetailsMap.put(62, ln);

		// Row for note 63
		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Health Care Surcharge");
		row1.appendCellChild(t, 6);

		t = new Label("63");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note63_AccountCodeField, 4);
		row1.appendCellChild(note63_AmountField.getComponent(), 2);
		row1.appendCellChild(note63_subFormField, 2);
		note63_subFormField.setStyle("color:green;font-weight:bold");

		note63_AccountCodeField.setMultiline(true);
		note63_AccountCodeField.setWidth("100%");

		note63_subFormField.setName("63");
		note63_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Health Care Surcharge");
		ln.add(note63_AmountField);
		noteDetailsMap.put(63, ln);

		// Row for note 64
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Environmental Protection Surcharge");
		row1.appendCellChild(t, 6);

		t = new Label("64");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note64_AccountCodeField, 4);
		row1.appendCellChild(note64_AmountField.getComponent(), 2);
		row1.appendCellChild(note64_subFormField, 2);
		note64_subFormField.setStyle("color:green;font-weight:bold");

		note64_AccountCodeField.setMultiline(true);
		note64_AccountCodeField.setWidth("100%");

		note64_subFormField.setName("64");
		note64_subFormField.addActionListener(this);

		ln = new Vector();
		ln.add("Environmental Protection Surcharge");
		ln.add(note64_AmountField);
		noteDetailsMap.put(64, ln);
	}

	private Groupbox grpSelectionPanel10 = new Groupbox();
	Panel parameterPanel10 = new Panel();

	WNumberEditor note65_AmountField = new WNumberEditor();
	WNumberEditor note66_AmountField = new WNumberEditor();

	private void addPart10() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel10.getChildren().clear();
		Caption c1 = new Caption("CLOSING BALANCE");
		grpSelectionPanel10.appendChild(c1);

		grpSelectionPanel10.appendChild(parameterPanel10);
		parameterPanel10.appendChild(parameterLayout);
		part10Tab.appendChild(grpSelectionPanel10);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		Label t = new Label("Items");
		row1.appendCellChild(t, 6);
		t.setStyle("font-weight:bold");

		t = new Label("Note");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("Amount");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		// data
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Closing Balance (VAT) [58 - (50 + 67) + The refund amount not approved]");
		row1.appendCellChild(t, 6);

		t = new Label("65");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note65_AmountField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Closing Balance (SD) [59 - (51 + 68) + The refund amount not approved]");
		row1.appendCellChild(t, 6);

		t = new Label("66");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note66_AmountField.getComponent(), 2);

	}

	private Groupbox grpSelectionPanel11 = new Groupbox();
	Panel parameterPanel11 = new Panel();

	WNumberEditor note67_AmountField = new WNumberEditor();
	WNumberEditor note68_AmountField = new WNumberEditor();

	Checkbox refundClosingBalanceField = new Checkbox();

	private void addPart11() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel11.getChildren().clear();
		Caption c1 = new Caption("REFUND");
		grpSelectionPanel11.appendChild(c1);

		grpSelectionPanel11.appendChild(parameterPanel11);
		parameterPanel11.appendChild(parameterLayout);
		part11Tab.appendChild(grpSelectionPanel11);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff;color:#666699;text-align: center;");

		Label t = new Label("");
		row1.appendCellChild(t, 8);

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff;text-align: center;");

		refundClosingBalanceField.setLabel("I am interested to get refund of my Closing Balance");
		row1.appendCellChild(refundClosingBalanceField, 8);
		refundClosingBalanceField.setStyle("font-weight:bold");

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff;color:#666699;text-align: center;");

		t = new Label("");
		row1.appendCellChild(t, 8);

		row1 = rows.newRow();
		row1.setStyle("background-color:#AFDCEC;color:#666699;text-align: center;");

		// header
		t = new Label("Items");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");

		t = new Label("Note");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		t = new Label("Amount");
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight:bold");

		// data
		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff");

		t = new Label("Requested Amount for Refund (VAT)");
		row1.appendCellChild(t, 4);

		t = new Label("67");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note67_AmountField.getComponent(), 2);

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff");

		t = new Label("Requested Amount for Refund (SD)");
		row1.appendCellChild(t, 4);

		t = new Label("68");
		row1.appendCellChild(t, 2);
		t.setStyle("text-align: center;");

		row1.appendCellChild(note68_AmountField.getComponent(), 2);

	}

	private Groupbox grpSelectionPanel12 = new Groupbox();
	Panel parameterPanel12 = new Panel();

	Textbox NameField = new Textbox();
	Textbox DesignationField = new Textbox();
	Textbox MobileNumberField = new Textbox();
	Textbox NID_PassportNoField = new Textbox();
	Textbox EmailField = new Textbox();

	private void addPart12() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel12.getChildren().clear();
		Caption c1 = new Caption("DECLARATION");
		grpSelectionPanel12.appendChild(c1);

		grpSelectionPanel12.appendChild(parameterPanel12);
		parameterPanel12.appendChild(parameterLayout);
		part12Tab.appendChild(grpSelectionPanel12);

		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff;");

		Label t = new Label("Name");
		t.setStyle("font-weight:bold");
		row1.appendCellChild(t, 5);
		row1.appendCellChild(NameField, 30);
		ZKUpdateUtil.setWidth(NameField, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff;");

		t = new Label("Designation");
		t.setStyle("font-weight:bold");
		row1.appendCellChild(t, 5);
		row1.appendCellChild(DesignationField, 30);
		ZKUpdateUtil.setWidth(DesignationField, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff;");

		t = new Label("Mobile Number");
		t.setStyle("font-weight:bold");
		row1.appendCellChild(t, 5);
		row1.appendCellChild(MobileNumberField, 30);
		ZKUpdateUtil.setWidth(MobileNumberField, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#f0f8ff;");

		t = new Label("National ID/Passport Number");
		t.setStyle("font-weight:bold");
		row1.appendCellChild(t, 5);
		row1.appendCellChild(NID_PassportNoField, 30);
		ZKUpdateUtil.setWidth(NID_PassportNoField, "100%");

		row1 = rows.newRow();
		row1.setStyle("background-color:#d7ecff;");

		t = new Label("Email");
		t.setStyle("font-weight:bold");
		row1.appendCellChild(t, 5);
		row1.appendCellChild(EmailField, 30);
		ZKUpdateUtil.setWidth(EmailField, "100%");

		grpSelectionPanel12.appendChild(confirmPanel);

	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();

		if (source instanceof Checkbox) {
			cmd_selection(source);
			enableOK();
		} else if (source == periodField) {
			C_Period_ID = 0;
			ListItem listitemLocator = periodField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				C_Period_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}

			pr = null;
			if (C_Period_ID > 0) {
				pr = new MPeriod(Env.getCtx(), C_Period_ID, null);
				getExistingRecord(pr);
			}
			addPartData();

		} else if (source == langField) {
			language = 0;
			ListItem listitemLocator = langField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				language = Integer.valueOf(locatorFieldvalue + "").intValue();
			}

			addDetailsPanel();
			addPartData();

		}else if (source instanceof Label) {
			if(source == t26) {
				showDebitData();
			}
			if(source == t31) {
				showCreditData();
			}			
		}
		else if (source instanceof Button) {

			if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
				if (isEntered) {
					return;
				} else {
					isEntered = true;
				}
				isCheck();
			} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
				SessionManager.getAppDesktop().closeActiveWindow();
			} else if (source == reCalculateBtn) {
				clearData();
				setNewData();

			} else {
				Button actbtn = (Button) source;
				String no = actbtn.getName();
				int noteNo = Integer.valueOf(no);
				System.out.println("noteNo " + noteNo);
				String lbl = "";
				String banglaNote = "";
				String banglaLbl = "";
				if (noteDetailsMap.containsKey(noteNo)) {
					Vector ln = (Vector) noteDetailsMap.get(noteNo);
					lbl = "" + ln.get(0);
					banglaNote = "" + ln.get(4);
					banglaLbl = "" + ln.get(5);
				}

				if (noteNo >= 1 && noteNo <= 23) {
					showInvGeneral(noteNo);
				}

				if (noteNo == 24) {
					showVDSByReceiver(noteNo);
				}

				if (noteNo == 29) {
					showVDSByDeliver(noteNo);
				}
				
				if (noteNo == 30) {
					showATData(noteNo);
				}

				if (noteNo >= 58 && noteNo <= 64) {
					showTreasuryData(noteNo);
				}				
			}
		}
	} // actionPerformed


	private void getExistingRecord(MPeriod pr) {
		String sql = "Select coalesce(T_ReturnFormData_ID,0) from T_ReturnFormData where C_Period_ID = " + C_Period_ID
				+ " and AD_Org_ID = " + AD_Org_ID + " and isActive ='Y' ";
		T_ReturnFormData_ID = DB.getSQLValue(null, sql);
	}

	private void setNewData() {

		Process_Return_Data prd = new Process_Return_Data();
		try {
			prd.prepare(C_Period_ID, AD_Org_ID);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		getExistingRecord(pr);
		if (T_ReturnFormData_ID > 0) {
			setExistingData(T_ReturnFormData_ID);
		}

		/*
		 * getBINData(); getInvoiceData(); getAdjustmentData(); getVDSData();
		 * getPaymentData(); getATData(); setPartData();
		 */

	}

	private BigDecimal note30_VAT = Env.ZERO;

	private void getATData() {

		note30_VAT = Env.ZERO;

		String sql = " SELECT " + "    coalesce (sum(ci2.advancetaxamt), 0) advancetaxamt " + " FROM  c_invoice ci "
				+ "    JOIN c_invoiceline ci2 ON (ci2.c_invoice_ID = ci.c_invoice_id) " + "WHERE "
				+ "     ci2.ad_client_id = " + AD_Client_ID + "    AND ci.docstatus IN ('CO', 'CL') "
				+ " and ci.dateAcct::date between" + "	'" + pr.getStartDate() + "'::date and '" + pr.getEndDate()
				+ "'::date  " + " and coalesce ((advancetaxamt), 0) > 0  " + " group by ci.dateAcct::date";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				note30_VAT = rs.getBigDecimal(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	protected void updateAmount(int noteNo, Vector amountList) {
		if (amountList != null && noteNo > 0) {

			BigDecimal note9_value = Env.ZERO;
			BigDecimal note9_vatAmt = Env.ZERO;
			BigDecimal note9_sdAmt = Env.ZERO;

			BigDecimal note23_value = Env.ZERO;
			BigDecimal note23_vatAmt = Env.ZERO;

			BigDecimal value = (BigDecimal) amountList.get(0);
			BigDecimal vatamt = (BigDecimal) amountList.get(1);
			BigDecimal sdAmt = (BigDecimal) amountList.get(2);

			// part 3
			if (noteNo == 1) {
				note1_valueField.setValue(value);
				note1_VATField.setValue(vatamt);
				note1_SDField.setValue(sdAmt);
			}

			if (noteNo == 2) {
				note2_valueField.setValue(value);
				note2_VATField.setValue(vatamt);
				note2_SDField.setValue(sdAmt);
			}

			if (noteNo == 3) {
				note3_valueField.setValue(value);
				note3_VATField.setValue(vatamt);
				note3_SDField.setValue(sdAmt);
			}

			if (noteNo == 4) {
				note4_valueField.setValue(value);
				note4_VATField.setValue(vatamt);
				note4_SDField.setValue(sdAmt);
			}

			if (noteNo == 5) {
				note5_valueField.setValue(value);
				note5_VATField.setValue(vatamt);
				note5_SDField.setValue(sdAmt);
			}

			if (noteNo == 6) {
				note6_valueField.setValue(value);
				note6_VATField.setValue(vatamt);
				note6_SDField.setValue(sdAmt);
			}

			if (noteNo == 7) {
				note7_valueField.setValue(value);
				note7_VATField.setValue(vatamt);
				note7_SDField.setValue(sdAmt);
			}

			if (noteNo == 8) {
				note8_valueField.setValue(value);
				note8_VATField.setValue(vatamt);
				note8_SDField.setValue(sdAmt);
			}

			// part 4
			if (noteNo == 10) {
				note10_valueField.setValue(value);
				note10_VATField.setValue(vatamt);
			}

			if (noteNo == 11) {
				note11_valueField.setValue(value);
				note11_VATField.setValue(vatamt);
			}

			if (noteNo == 12) {
				note12_valueField.setValue(value);
				note12_VATField.setValue(vatamt);
			}

			if (noteNo == 13) {
				note13_valueField.setValue(value);
				note13_VATField.setValue(vatamt);
			}

			if (noteNo == 14) {
				note14_valueField.setValue(value);
				note14_VATField.setValue(vatamt);
			}

			if (noteNo == 15) {
				note15_valueField.setValue(value);
				note15_VATField.setValue(vatamt);
			}

			if (noteNo == 16) {
				note16_valueField.setValue(value);
				note16_VATField.setValue(vatamt);
			}

			if (noteNo == 17) {
				note17_valueField.setValue(value);
				note17_VATField.setValue(vatamt);
			}

			if (noteNo == 18) {
				note18_valueField.setValue(value);
				note18_VATField.setValue(vatamt);
			}

			if (noteNo == 19) {
				note19_valueField.setValue(value);
				note19_VATField.setValue(vatamt);
			}

			if (noteNo == 20) {
				note20_valueField.setValue(value);
				note20_VATField.setValue(vatamt);
			}

			if (noteNo == 21) {
				note21_valueField.setValue(value);
				note21_VATField.setValue(vatamt);
			}

			if (noteNo == 22) {
				note22_valueField.setValue(value);
				note22_VATField.setValue(vatamt);
			}

			// total

			if (noteNo >= 1 && noteNo <= 8) {

				for (int i = 1; i <= 8; i++) {
					Vector ln = (Vector) noteDetailsMap.get(i);

					WNumberEditor valueField = (WNumberEditor) ln.get(1);
					WNumberEditor vatField = (WNumberEditor) ln.get(2);
					WNumberEditor sdField = (WNumberEditor) ln.get(3);
					value = (BigDecimal) valueField.getValue();
					vatamt = (BigDecimal) vatField.getValue();
					sdAmt = (BigDecimal) sdField.getValue();

					if (value == null)
						value = Env.ZERO;
					if (vatamt == null)
						vatamt = Env.ZERO;
					if (sdAmt == null)
						sdAmt = Env.ZERO;

					note9_value = note9_value.add(value);
					note9_vatAmt = note9_vatAmt.add(vatamt);
					note9_sdAmt = note9_sdAmt.add(sdAmt);
				}

				// note 9
				note9_valueField.setValue(note9_value);
				note9_VATField.setValue(note9_vatAmt);
				note9_SDField.setValue(note9_sdAmt);

			}

			if (noteNo >= 10 && noteNo <= 22) {

				for (int i = 10; i <= 22; i++) {
					Vector ln = (Vector) noteDetailsMap.get(i);

					WNumberEditor valueField = (WNumberEditor) ln.get(1);
					WNumberEditor vatField = (WNumberEditor) ln.get(2);
					value = (BigDecimal) valueField.getValue();
					vatamt = (BigDecimal) vatField.getValue();

					note23_value = note23_value.add(value);
					note23_vatAmt = note23_vatAmt.add(vatamt);
				}

				// note 23
				note23_valueField.setValue(note23_value);
				note23_VATField.setValue(note23_vatAmt);

			}
		}
	}

	private void addPartData() {

		setNewData();
		/*
		clearData();
		if (T_ReturnFormData_ID > 0) {
			setExistingData(T_ReturnFormData_ID);
		} else {
			setNewData();
		}
		*/
	}

	private void accessOff() {
		BINField.setReadonly(true);
		TaxpayerNameField.setReadonly(true);
		TaxpayerAddressField.setReadonly(true);
		OwnershipTypeField.setReadonly(true);
		EconomicActivityField.setReadonly(true);
		// part 2
		TAXperiodField.setEnabled(false);
		// MainReturnfield.setEnabled(false);
		// LateReturnfield.setEnabled(false);
		// AmendedReturnfield.setEnabled(false);
		// AlternativeReturnfield.setEnabled(false);
		// AnyActivitiesfield.setEnabled(false);
		// SubmissionDatefield.setReadWrite(false);

		note1_valueField.setReadWrite(false);
		note1_VATField.setReadWrite(false);
		note1_SDField.setReadWrite(false);

		note2_valueField.setReadWrite(false);
		note2_VATField.setReadWrite(false);
		note2_SDField.setReadWrite(false);

		note3_valueField.setReadWrite(false);
		note3_VATField.setReadWrite(false);
		note3_SDField.setReadWrite(false);

		note4_valueField.setReadWrite(false);
		note4_VATField.setReadWrite(false);
		note4_SDField.setReadWrite(false);

		note5_valueField.setReadWrite(false);
		note5_VATField.setReadWrite(false);
		note5_SDField.setReadWrite(false);

		note6_valueField.setReadWrite(false);
		note6_VATField.setReadWrite(false);
		note6_SDField.setReadWrite(false);

		note7_valueField.setReadWrite(false);
		note7_VATField.setReadWrite(false);
		note7_SDField.setReadWrite(false);

		note8_valueField.setReadWrite(false);
		note8_VATField.setReadWrite(false);
		note8_SDField.setReadWrite(false);

		note9_valueField.setReadWrite(false);
		note9_VATField.setReadWrite(false);
		note9_SDField.setReadWrite(false);

		note10_valueField.setReadWrite(false);
		note10_VATField.setReadWrite(false);

		note11_valueField.setReadWrite(false);
		note11_VATField.setReadWrite(false);

		note12_valueField.setReadWrite(false);
		note12_VATField.setReadWrite(false);

		note13_valueField.setReadWrite(false);
		note13_VATField.setReadWrite(false);

		note14_valueField.setReadWrite(false);
		note14_VATField.setReadWrite(false);

		note15_valueField.setReadWrite(false);
		note15_VATField.setReadWrite(false);

		note16_valueField.setReadWrite(false);
		note16_VATField.setReadWrite(false);

		note17_valueField.setReadWrite(false);
		note17_VATField.setReadWrite(false);

		note18_valueField.setReadWrite(false);
		note18_VATField.setReadWrite(false);

		note19_valueField.setReadWrite(false);
		note19_VATField.setReadWrite(false);

		note20_valueField.setReadWrite(false);
		note20_VATField.setReadWrite(false);

		note21_valueField.setReadWrite(false);
		note21_VATField.setReadWrite(false);

		note22_valueField.setReadWrite(false);
		note22_VATField.setReadWrite(false);

		note23_valueField.setReadWrite(false);
		note23_VATField.setReadWrite(false);
		note24_VATField.setReadWrite(false);
		note25_VATField.setReadWrite(false);
		note26_VATField.setReadWrite(false);
		note27_VATField.setReadWrite(false);
		note28_VATField.setReadWrite(false);
		note29_VATField.setReadWrite(false);
		note30_VATField.setReadWrite(false);
		note31_VATField.setReadWrite(false);
		note32_VATField.setReadWrite(false);
		note33_VATField.setReadWrite(false);
		note34_AmountField.setReadWrite(false);
		note35_AmountField.setReadWrite(false);
		note36_AmountField.setReadWrite(false);
		note37_AmountField.setReadWrite(false);
		note38_AmountField.setReadWrite(false);
		note39_AmountField.setReadWrite(false);
		note40_AmountField.setReadWrite(false);
		note41_AmountField.setReadWrite(false);
		note42_AmountField.setReadWrite(false);
		note43_AmountField.setReadWrite(false);
		note44_AmountField.setReadWrite(false);
		note45_AmountField.setReadWrite(false);
		note46_AmountField.setReadWrite(false);
		note47_AmountField.setReadWrite(false);
		note48_AmountField.setReadWrite(false);
		note49_AmountField.setReadWrite(false);
		note50_AmountField.setReadWrite(false);
		note51_AmountField.setReadWrite(false);
		note52_AmountField.setReadWrite(false);
		note53_AmountField.setReadWrite(false);
		note54_AmountField.setReadWrite(false);
		note55_AmountField.setReadWrite(false);
		note56_AmountField.setReadWrite(false);
		note57_AmountField.setReadWrite(false);
		note58_AmountField.setReadWrite(false);
		note59_AmountField.setReadWrite(false);
		note60_AmountField.setReadWrite(false);
		note61_AmountField.setReadWrite(false);
		note62_AmountField.setReadWrite(false);
		note63_AmountField.setReadWrite(false);
		note64_AmountField.setReadWrite(false);
		note65_AmountField.setReadWrite(false);
		note66_AmountField.setReadWrite(false);

		// refundClosingBalanceField.setSelected(false);
		note67_AmountField.setReadWrite(false);
		note68_AmountField.setReadWrite(false);
		//

		// NameField.setReadonly(true);
		// DesignationField.setReadonly(true);
		// MobileNumberField.setReadonly(true);
		// NID_PassportNoField.setReadonly(true);
		// EmailField.setReadonly(true);

		note58_AccountCodeField.setReadonly(true);
		note59_AccountCodeField.setReadonly(true);
		note60_AccountCodeField.setReadonly(true);
		note61_AccountCodeField.setReadonly(true);
		note62_AccountCodeField.setReadonly(true);
		note63_AccountCodeField.setReadonly(true);
		note64_AccountCodeField.setReadonly(true);
	}

	private void setExistingData(int T_ReturnFormData_ID) {
		X_T_ReturnFormData rd = new X_T_ReturnFormData(Env.getCtx(), T_ReturnFormData_ID, null);

		//
		BINField.setValue(rd.getTaxID());
		TaxpayerNameField.setValue(rd.getTaxpayer());
		TaxpayerAddressField.setValue(rd.getAddress());
		OwnershipTypeField.setValue(rd.getReference());
		EconomicActivityField.setValue(rd.getEconomicActivity());

		// part 2
		taxC_Period_ID = rd.getC_Period_ID();
		TAXperiodField.setValue(pr.getName());

		if (rd.getReturnType().equals("MR")) {
			MainReturnfield.setSelected(true);
		}
		if (rd.getReturnType().equals("LR")) {
			LateReturnfield.setSelected(true);
		}
		if (rd.getReturnType().equals("AR")) {
			AmendedReturnfield.setSelected(true);
		}
		if (rd.getReturnType().equals("FR")) {
			AlternativeReturnfield.setSelected(true);
		}
		if (rd.isAnyActivity()) {
			AnyActivitiesfield.setSelected(true);
		}
		if (rd.getDateTrx() != null) {
			SubmissionDatefield.setValue(rd.getDateTrx());
		}

		// part 3
		note1_valueField.setValue(rd.getNote1_Value());
		note1_VATField.setValue(rd.getNote1_VAT());
		note1_SDField.setValue(rd.getNote1_SD());

		note2_valueField.setValue(rd.getNote2_Value());
		note2_VATField.setValue(rd.getNote2_VAT());
		note2_SDField.setValue(rd.getNote2_SD());

		note3_valueField.setValue(rd.getNote3_Value());
		note3_VATField.setValue(rd.getNote3_VAT());
		note3_SDField.setValue(rd.getNote3_SD());

		note4_valueField.setValue(rd.getNote4_Value());
		note4_VATField.setValue(rd.getNote4_VAT());
		note4_SDField.setValue(rd.getNote4_SD());

		note5_valueField.setValue(rd.getNote5_Value());
		note5_VATField.setValue(rd.getNote5_VAT());
		note5_SDField.setValue(rd.getNote5_SD());

		note6_valueField.setValue(rd.getNote6_Value());
		note6_VATField.setValue(rd.getNote6_VAT());
		note6_SDField.setValue(rd.getNote6_SD());

		note7_valueField.setValue(rd.getNote7_Value());
		note7_VATField.setValue(rd.getNote7_VAT());
		note7_SDField.setValue(rd.getNote7_SD());

		note8_valueField.setValue(rd.getNote8_Value());
		note8_VATField.setValue(rd.getNote8_VAT());
		note8_SDField.setValue(rd.getNote8_SD());

		note9_valueField.setValue(rd.getNote9_Value());
		note9_VATField.setValue(rd.getNote9_VAT());
		note9_SDField.setValue(rd.getNote9_SD());

		// 4
		note10_valueField.setValue(rd.getNote10_Value());
		note10_VATField.setValue(rd.getNote10_VAT());

		note11_valueField.setValue(rd.getNote11_Value());
		note11_VATField.setValue(rd.getNote11_VAT());

		note12_valueField.setValue(rd.getNote12_Value());
		note12_VATField.setValue(rd.getNote12_VAT());

		note13_valueField.setValue(rd.getNote13_Value());
		note13_VATField.setValue(rd.getNote13_VAT());

		note14_valueField.setValue(rd.getNote14_Value());
		note14_VATField.setValue(rd.getNote14_VAT());

		note15_valueField.setValue(rd.getNote15_Value());
		note15_VATField.setValue(rd.getNote15_VAT());

		note16_valueField.setValue(rd.getNote16_Value());
		note16_VATField.setValue(rd.getNote16_VAT());

		note17_valueField.setValue(rd.getNote17_Value());
		note17_VATField.setValue(rd.getNote17_VAT());

		note18_valueField.setValue(rd.getNote18_Value());
		note18_VATField.setValue(rd.getNote18_VAT());

		note19_valueField.setValue(rd.getNote19_Value());
		note19_VATField.setValue(rd.getNote19_VAT());

		note20_valueField.setValue(rd.getNote20_Value());
		note20_VATField.setValue(rd.getNote20_VAT());

		note21_valueField.setValue(rd.getNote21_Value());
		note21_VATField.setValue(rd.getNote21_VAT());

		note22_valueField.setValue(rd.getNote22_Value());
		note22_VATField.setValue(rd.getNote22_VAT());

		note23_valueField.setValue(rd.getNote23_Value());
		note23_VATField.setValue(rd.getNote23_VAT());

		// 5
		note24_VATField.setValue(rd.getNote24_VAT());
		note25_VATField.setValue(rd.getNote25_VAT());
		note26_VATField.setValue(rd.getNote26_VAT());
		note27_VATField.setValue(rd.getNote27_VAT());
		note28_VATField.setValue(rd.getNote28_VAT());
		// 6
		note29_VATField.setValue(rd.getNote29_VAT());
		note30_VATField.setValue(rd.getNote30_VAT());
		note31_VATField.setValue(rd.getNote31_VAT());
		note32_VATField.setValue(rd.getNote32_VAT());
		note33_VATField.setValue(rd.getNote33_VAT());

		// 7
		note34_AmountField.setValue(rd.getNote34_Amount());
		note35_AmountField.setValue(rd.getNote35_Amount());
		note36_AmountField.setValue(rd.getNote36_Amount());
		note37_AmountField.setValue(rd.getNote37_Amount());
		note38_AmountField.setValue(rd.getNote38_Amount());
		note39_AmountField.setValue(rd.getNote39_Amount());
		note40_AmountField.setValue(rd.getNote40_Amount());
		note41_AmountField.setValue(rd.getNote41_Amount());
		note42_AmountField.setValue(rd.getNote42_Amount());
		note43_AmountField.setValue(rd.getNote43_Amount());
		note44_AmountField.setValue(rd.getNote44_Amount());
		note45_AmountField.setValue(rd.getNote45_Amount());
		note46_AmountField.setValue(rd.getNote46_Amount());
		note47_AmountField.setValue(rd.getNote47_Amount());
		note48_AmountField.setValue(rd.getNote48_Amount());
		note49_AmountField.setValue(rd.getNote49_Amount());
		note50_AmountField.setValue(rd.getNote50_Amount());
		note51_AmountField.setValue(rd.getNote51_Amount());
		note52_AmountField.setValue(rd.getNote52_Amount());
		note53_AmountField.setValue(rd.getNote53_Amount());
		// 8
		note54_AmountField.setValue(rd.getNote54_Amount());
		note55_AmountField.setValue(rd.getNote55_Amount());
		note56_AmountField.setValue(rd.getNote56_Amount());
		note57_AmountField.setValue(rd.getNote57_Amount());
		// 9
		note58_AmountField.setValue(rd.getNote58_Amount());
		note59_AmountField.setValue(rd.getNote59_Amount());
		note60_AmountField.setValue(rd.getNote60_Amount());
		note61_AmountField.setValue(rd.getNote61_Amount());
		note62_AmountField.setValue(rd.getNote62_Amount());
		note63_AmountField.setValue(rd.getNote63_Amount());
		note64_AmountField.setValue(rd.getNote64_Amount());

		// account code
		note58_AccountCodeField.setValue(rd.getNote58_AccountCode());
		note59_AccountCodeField.setValue(rd.getNote59_AccountCode());
		note60_AccountCodeField.setValue(rd.getNote60_AccountCode());
		note61_AccountCodeField.setValue(rd.getNote61_AccountCode());
		note62_AccountCodeField.setValue(rd.getNote62_AccountCode());
		note63_AccountCodeField.setValue(rd.getNote63_AccountCode());
		note64_AccountCodeField.setValue(rd.getNote64_AccountCode());
		//
		// 10
		if (rd.isRefund()) {
			refundClosingBalanceField.setSelected(true);
		}
		note65_AmountField.setValue(rd.getNote65_Amount());
		note66_AmountField.setValue(rd.getNote66_Amount());
		// 11
		note67_AmountField.setValue(rd.getNote67_Amount());
		note68_AmountField.setValue(rd.getNote68_Amount());

		NameField.setValue(rd.getName());
		DesignationField.setValue(rd.getDesignation());
		MobileNumberField.setValue(rd.getPhone());
		NID_PassportNoField.setValue(rd.getPOReference());
		EmailField.setValue(rd.getEMail());

		accessOff();
	}

	private ArrayList PaymentDataList = new ArrayList();

	private void getPaymentData() {

		PaymentDataList.clear();

		String sql = "select coalesce (tp.noteno,0), coalesce (sum(tp.payamt),0) payamt\n"
				+ ", string_agg((select ta.value||'_'||ta.name from t_accountcode ta where ta.t_accountcode_ID = tp.t_accountcode_ID  ),',') accountcode "
				+ " from t_paymentinovice tp  " + "where tp.processed ='Y' " + " and tp.dateacct::date between '"
				+ pr.getStartDate() + "'::date and '" + pr.getEndDate() + "'::date "
				+ " and coalesce (tp.noteno,0) > 0 " + " group by coalesce (tp.noteno,0) " + " ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // 0 noteno
				line.add(rs.getBigDecimal(2)); // 1 amount
				line.add(rs.getString(3)); // 2 accountcode
				PaymentDataList.add(line);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// cash data
		sql = "select coalesce (sum(tp.payamt),0) payamt " + " from t_paymentinovice tp  "
				+ " where tp.processed ='Y' and  tp.tendertype ='X' " + "  and tp.dateacct::date between '"
				+ pr.getStartDate() + "'::date and '" + pr.getEndDate() + "'::date " + "";

		note25Amt = DB.getSQLValueBD(null, sql, new Object[] {});

	}

	private ArrayList VDSDataList = new ArrayList();

	private void getVDSData() {

		VDSDataList.clear();

		String sql = "select coalesce (tv.noteno,0) noteno ,coalesce ( sum(tv.totalamt),0) totalamt\n"
				+ "from t_vds tv where coalesce (tv.noteno,0) > 0 " + " and tv.dateacct::date between '"
				+ pr.getStartDate() + "'::date and '" + pr.getEndDate() + "'::date "
				// + " and tv.processed ='Y' "
				+ " group by  coalesce (tv.noteno,0)  " + " ORDER BY  noteno";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // 0 noteno
				line.add(rs.getBigDecimal(2)); // 1 amount
				VDSDataList.add(line);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

	}

	private ArrayList AdjustmentDataList = new ArrayList();

	private void getAdjustmentData() {

		AdjustmentDataList.clear();

		String sql = "select  " + "	coalesce (tna2.noteno,0) noteno, sum(tna2.amount) amount " + "FROM "
				+ "    t_note_adjustment tna "
				+ "    JOIN t_note_adjustmentline tna2 ON (tna.t_note_adjustment_id = tna2.t_note_adjustment_id) "
				+ "WHERE " + "    tna.c_period_id = " + C_Period_ID + " AND tna.isactive = 'Y' AND tna2.isactive = 'Y' "
				+ "GROUP BY " + "    noteno " + "ORDER BY " + "    noteno";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // 0 noteno
				line.add(rs.getBigDecimal(2)); // 1 amount
				AdjustmentDataList.add(line);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

	}

	private void clearData() {

		BINField.setValue("");
		TaxpayerNameField.setValue("");
		TaxpayerAddressField.setValue("");
		OwnershipTypeField.setValue("");
		EconomicActivityField.setValue("");
		// part 2
		taxC_Period_ID = 0;
		TAXperiodField.setValue("");
		MainReturnfield.setSelected(false);
		LateReturnfield.setSelected(false);
		AmendedReturnfield.setSelected(false);
		AlternativeReturnfield.setSelected(false);
		AnyActivitiesfield.setSelected(false);
		SubmissionDatefield.setValue(null);

		note1_valueField.setValue(Env.ZERO);
		note1_VATField.setValue(Env.ZERO);
		note1_SDField.setValue(Env.ZERO);

		note2_valueField.setValue(Env.ZERO);
		note2_VATField.setValue(Env.ZERO);
		note2_SDField.setValue(Env.ZERO);

		note3_valueField.setValue(Env.ZERO);
		note3_VATField.setValue(Env.ZERO);
		note3_SDField.setValue(Env.ZERO);

		note4_valueField.setValue(Env.ZERO);
		note4_VATField.setValue(Env.ZERO);
		note4_SDField.setValue(Env.ZERO);

		note5_valueField.setValue(Env.ZERO);
		note5_VATField.setValue(Env.ZERO);
		note5_SDField.setValue(Env.ZERO);

		note6_valueField.setValue(Env.ZERO);
		note6_VATField.setValue(Env.ZERO);
		note6_SDField.setValue(Env.ZERO);

		note7_valueField.setValue(Env.ZERO);
		note7_VATField.setValue(Env.ZERO);
		note7_SDField.setValue(Env.ZERO);

		note8_valueField.setValue(Env.ZERO);
		note8_VATField.setValue(Env.ZERO);
		note8_SDField.setValue(Env.ZERO);

		note9_valueField.setValue(Env.ZERO);
		note9_VATField.setValue(Env.ZERO);
		note9_SDField.setValue(Env.ZERO);

		note10_valueField.setValue(Env.ZERO);
		note10_VATField.setValue(Env.ZERO);

		note11_valueField.setValue(Env.ZERO);
		note11_VATField.setValue(Env.ZERO);

		note12_valueField.setValue(Env.ZERO);
		note12_VATField.setValue(Env.ZERO);

		note13_valueField.setValue(Env.ZERO);
		note13_VATField.setValue(Env.ZERO);

		note14_valueField.setValue(Env.ZERO);
		note14_VATField.setValue(Env.ZERO);

		note15_valueField.setValue(Env.ZERO);
		note15_VATField.setValue(Env.ZERO);

		note16_valueField.setValue(Env.ZERO);
		note16_VATField.setValue(Env.ZERO);

		note17_valueField.setValue(Env.ZERO);
		note17_VATField.setValue(Env.ZERO);

		note18_valueField.setValue(Env.ZERO);
		note18_VATField.setValue(Env.ZERO);

		note19_valueField.setValue(Env.ZERO);
		note19_VATField.setValue(Env.ZERO);

		note20_valueField.setValue(Env.ZERO);
		note20_VATField.setValue(Env.ZERO);

		note21_valueField.setValue(Env.ZERO);
		note21_VATField.setValue(Env.ZERO);

		note22_valueField.setValue(Env.ZERO);
		note22_VATField.setValue(Env.ZERO);

		note23_valueField.setValue(Env.ZERO);
		note23_VATField.setValue(Env.ZERO);
		note24_VATField.setValue(Env.ZERO);
		note25_VATField.setValue(Env.ZERO);
		note26_VATField.setValue(Env.ZERO);
		note27_VATField.setValue(Env.ZERO);
		note28_VATField.setValue(Env.ZERO);
		note29_VATField.setValue(Env.ZERO);
		note30_VATField.setValue(Env.ZERO);
		note31_VATField.setValue(Env.ZERO);
		note32_VATField.setValue(Env.ZERO);
		note33_VATField.setValue(Env.ZERO);
		note34_AmountField.setValue(Env.ZERO);
		note35_AmountField.setValue(Env.ZERO);
		note36_AmountField.setValue(Env.ZERO);
		note37_AmountField.setValue(Env.ZERO);
		note38_AmountField.setValue(Env.ZERO);
		note39_AmountField.setValue(Env.ZERO);
		note40_AmountField.setValue(Env.ZERO);
		note41_AmountField.setValue(Env.ZERO);
		note42_AmountField.setValue(Env.ZERO);
		note43_AmountField.setValue(Env.ZERO);
		note44_AmountField.setValue(Env.ZERO);
		note45_AmountField.setValue(Env.ZERO);
		note46_AmountField.setValue(Env.ZERO);
		note47_AmountField.setValue(Env.ZERO);
		note48_AmountField.setValue(Env.ZERO);
		note49_AmountField.setValue(Env.ZERO);
		note50_AmountField.setValue(Env.ZERO);
		note51_AmountField.setValue(Env.ZERO);
		note52_AmountField.setValue(Env.ZERO);
		note53_AmountField.setValue(Env.ZERO);
		note54_AmountField.setValue(Env.ZERO);
		note55_AmountField.setValue(Env.ZERO);
		note56_AmountField.setValue(Env.ZERO);
		note57_AmountField.setValue(Env.ZERO);
		note58_AmountField.setValue(Env.ZERO);
		note59_AmountField.setValue(Env.ZERO);
		note60_AmountField.setValue(Env.ZERO);
		note61_AmountField.setValue(Env.ZERO);
		note62_AmountField.setValue(Env.ZERO);
		note63_AmountField.setValue(Env.ZERO);
		note64_AmountField.setValue(Env.ZERO);
		note65_AmountField.setValue(Env.ZERO);
		note66_AmountField.setValue(Env.ZERO);

		refundClosingBalanceField.setSelected(false);
		note67_AmountField.setValue(Env.ZERO);
		note68_AmountField.setValue(Env.ZERO);
		//

		NameField.setValue("");
		DesignationField.setValue("");
		MobileNumberField.setValue("");
		NID_PassportNoField.setValue("");
		EmailField.setValue("");

		note58_AccountCodeField.setValue("");
		note59_AccountCodeField.setValue("");
		note60_AccountCodeField.setValue("");
		note61_AccountCodeField.setValue("");
		note62_AccountCodeField.setValue("");
		note63_AccountCodeField.setValue("");
		note64_AccountCodeField.setValue("");
	}

	Vector bindata = new Vector();

	private void getBINData() {
		bindata.clear();

		String sql = " SELECT  "
				+ "		coalesce( (select ao2.taxid from ad_orginfo ao2 where (ao2.ad_org_ID = ao.ad_org_ID ) fetch first row only ),'') binNo "
				+ "    , coalesce(ao.name,'') taxpayer "
				+ "    , coalesce((select coalesce (cl.address1,'')||','|| coalesce (cl.city,'') || '-' || coalesce (cl.postal,'') from  ad_orginfo ao2  "
				+ "    	join c_location cl on (cl.c_location_ID = ao2.c_location_ID) where (ao2.ad_org_ID = ao.ad_org_ID )  "
				+ "    fetch first row only ),'') address"
				+ " , coalesce((select  bins.reference from T_BINSetup bins where bins.AD_Org_ID = ao.AD_Org_ID  fetch first row only ),'') Ownership "
				+ " , coalesce((select  bins.Description from T_BINSetup bins where bins.AD_Org_ID = ao.AD_Org_ID  fetch first row only ),'') Activity "
				+ " FROM  ad_org ao " + "WHERE " + "     ao.ad_org_ID = " + AD_Org_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				bindata.add(rs.getString(1)); // 0 binNo
				bindata.add(rs.getString(2)); // 1 taxpayer
				bindata.add(rs.getString(3)); // 2 address
				bindata.add(rs.getString(4)); // 3 Ownership
				bindata.add(rs.getString(5));// 4 Activity
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	private ArrayList invoiceDataList = new ArrayList();

	private void getInvoiceData() {
		invoiceDataList.clear();

		String extQ = "select coalesce (nomonths,0) from t_binsetup tb WHERE  tb.ad_org_ID = " + AD_Org_ID
				+ " and isactive ='Y' fetch first row only ";
		int noMonths = DB.getSQLValue(null, extQ);

		String sql = " SELECT "
				+ "    ci2.noteno,  coalesce(sum(ci2.linenetamt), 0) linenetamt, coalesce(sum(ci2.taxamt), 0) vatamt "
				+ "    , coalesce(sum(ci2.supplementarydutyamt), 0) sdAmt "
				+ " , coalesce (sum(advancetaxamt), 0) advancetaxamt " + " FROM  c_invoice ci "
				+ "    JOIN c_invoiceline ci2 ON (ci2.c_invoice_ID = ci.c_invoice_id) " + "WHERE "
				+ "     ci2.ad_client_id = " + AD_Client_ID + "  and ci2.noteno > 0 "
				+ "    AND ci.docstatus IN ('CO', 'CL') " + " and ci2.ITCDate::date between" + "	'"
				+ pr.getStartDate() + "'::date " + " and '" + pr.getEndDate() + "'::date  "
				/*
				 * + "	 date_trunc('month', '" + pr.getStartDate() + "'::date-interval '" +
				 * noMonths + " months')::date " + " and '" + pr.getEndDate() + "'::date  "
				 */
				+ "GROUP BY " + "    ci2.noteno, ci.ad_org_ID " + "order by  " + "	ci2.noteno ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // 0 noteno
				line.add(rs.getBigDecimal(2)); // 1 linenetamt
				line.add(rs.getBigDecimal(3)); // 2 vatamt
				line.add(rs.getBigDecimal(4)); // 3 sdAmt
				line.add(rs.getBigDecimal(5)); // 4 advancetaxamt
				invoiceDataList.add(line);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	BigDecimal note52Amt = Env.ZERO;
	BigDecimal note53Amt = Env.ZERO;
	BigDecimal note25Amt = Env.ZERO;

	private void setPartData() {

		// part 1
		if (bindata != null) {
			BINField.setValue("" + bindata.get(0));
			TaxpayerNameField.setValue("" + bindata.get(1));
			TaxpayerAddressField.setValue("" + bindata.get(2));
			OwnershipTypeField.setValue("" + bindata.get(3));
			EconomicActivityField.setValue("" + bindata.get(4));
		}

		// part 2
		taxC_Period_ID = C_Period_ID;
		if (taxC_Period_ID > 0) {
			// pr = new MPeriod(Env.getCtx(), taxC_Period_ID, null);
			TAXperiodField.setValue(pr.getName());
		}

		// part3
		updateInvoiceData();
		updateAdjustmentData();
		getLastPeriodData();
		updateVDSData();
		updatePaymentData();
		addRestTotalPart();

	}

	private void updatePaymentData() {
		if (PaymentDataList.size() > 0) {
			for (int i = 0; i < PaymentDataList.size(); i++) {
				Vector noteLine = (Vector) PaymentDataList.get(i);
				int noteNo = (Integer) noteLine.get(0);
				BigDecimal value = (BigDecimal) noteLine.get(1);
				String accountcode = "" + noteLine.get(2);

				if (noteNo == 24) {
					note24_VATField.setValue(value);
				}

				//
				if (noteNo == 58) {
					note58_AmountField.setValue(value);
					note58_AccountCodeField.setValue(accountcode);
				}
				if (noteNo == 59) {
					note59_AmountField.setValue(value);
					note59_AccountCodeField.setValue(accountcode);
				}
				if (noteNo == 60) {
					note60_AmountField.setValue(value);
					note60_AccountCodeField.setValue(accountcode);
				}
				if (noteNo == 61) {
					note61_AmountField.setValue(value);
					note61_AccountCodeField.setValue(accountcode);
				}
				if (noteNo == 62) {
					note62_AmountField.setValue(value);
					note62_AccountCodeField.setValue(accountcode);
				}
				if (noteNo == 63) {
					note63_AmountField.setValue(value);
					note63_AccountCodeField.setValue(accountcode);
				}
				if (noteNo == 64) {
					note64_AmountField.setValue(value);
					note64_AccountCodeField.setValue(accountcode);
				}
				//
			}
		}

		if (note25Amt != null) {
			note25_VATField.setValue(note25Amt);
		}
	}

	private void updateVDSData() {
		if (VDSDataList.size() > 0) {
			for (int i = 0; i < VDSDataList.size(); i++) {
				Vector noteLine = (Vector) VDSDataList.get(i);
				int noteNo = (Integer) noteLine.get(0);
				BigDecimal value = (BigDecimal) noteLine.get(1);

				if (noteNo == 29) {
					note29_VATField.setValue(value);
				}
			}
		}
	}

	private void getLastPeriodData() {

		note52Amt = Env.ZERO;
		note53Amt = Env.ZERO;

		// last period
		String sql = "  select coalesce(note52_amount,0) note52_amount, coalesce(note53_amount,0) note53_amount\n"
				+ "    from t_returnformdata tr  " + "    where tr.isactive='Y' "
				+ "    and tr.c_period_id  = (select coalesce(cp.c_period_id,0) from c_period cp where cp.ad_client_id=   "
				+ AD_Client_ID + "    	and ('" + pr.getStartDate()
				+ "'::date-5)::date between cp.startdate and cp.enddate )";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				note52Amt = rs.getBigDecimal(1);
				note53Amt = rs.getBigDecimal(2);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	private void addRestTotalPart() {

		// part 5
		BigDecimal note28Amt = Env.ZERO;
		if (note24_VATField.getValue() != null) {
			note28Amt = note28Amt.add((BigDecimal) note24_VATField.getValue());
		}
		if (note25_VATField.getValue() != null) {
			note28Amt = note28Amt.add((BigDecimal) note25_VATField.getValue());
		}
		if (note26_VATField.getValue() != null) {
			note28Amt = note28Amt.add((BigDecimal) note26_VATField.getValue());
		}
		if (note27_VATField.getValue() != null) {
			note28Amt = note28Amt.add((BigDecimal) note27_VATField.getValue());
		}
		note28_VATField.setValue(note28Amt);

		// part 6
		BigDecimal note33Amt = Env.ZERO;
		if (note29_VATField.getValue() != null) {
			note33Amt = note33Amt.add((BigDecimal) note29_VATField.getValue());
		}
		if (note30_VATField.getValue() != null) {
			note33Amt = note33Amt.add((BigDecimal) note30_VATField.getValue());
		}
		if (note31_VATField.getValue() != null) {
			note33Amt = note33Amt.add((BigDecimal) note31_VATField.getValue());
		}
		if (note32_VATField.getValue() != null) {
			note33Amt = note33Amt.add((BigDecimal) note32_VATField.getValue());
		}
		note33_VATField.setValue(note33Amt);

		// 34 Net Payable VAT for the Tax Period (Section- 45) ( 9C-23B+28-33)
		BigDecimal note34Amt = Env.ZERO;
		if (note9_VATField.getValue() != null) {
			note34Amt = note34Amt.add((BigDecimal) note9_VATField.getValue());
		}
		if (note23_VATField.getValue() != null) {
			note34Amt = note34Amt.subtract((BigDecimal) note23_VATField.getValue());
		}
		if (note28_VATField.getValue() != null) {
			note34Amt = note34Amt.add((BigDecimal) note28_VATField.getValue());
		}
		if (note33_VATField.getValue() != null) {
			note34Amt = note34Amt.subtract((BigDecimal) note33_VATField.getValue());
		}
		note34_AmountField.setValue(note34Amt);

		// 52 Closing Balance of Last Tax Period (VAT)
		note52_AmountField.setValue(note52Amt);
		// 53 Closing Balance of Last Tax Period (SD)
		note53_AmountField.setValue(note53Amt);

		// 35 Net Payable VAT for the Tax Period after Adjustment with Closing Balance
		// and balance of form 18.6 [34-(52+56)]
		BigDecimal note35Amt = Env.ZERO;

		if (note34_AmountField.getValue() != null) {
			note35Amt = note35Amt.add((BigDecimal) note34_AmountField.getValue());
		}
		if (note52_AmountField.getValue() != null) {
			note35Amt = note35Amt.subtract((BigDecimal) note52_AmountField.getValue());
		}
		if (note56_AmountField.getValue() != null) {
			note35Amt = note35Amt.subtract((BigDecimal) note56_AmountField.getValue());
		}
		note35_AmountField.setValue(note35Amt);

		// 36 Net Payable Supplementary Duty for the Tax Period (Before adjustment with
		// Closing Balance) [9B+38-(39+40)]
		BigDecimal note36Amt = Env.ZERO;
		if (note9_SDField.getValue() != null) {
			note36Amt = note36Amt.add((BigDecimal) note9_SDField.getValue());
		}
		if (note38_AmountField.getValue() != null) {
			note36Amt = note36Amt.add((BigDecimal) note38_AmountField.getValue());
		}
		if (note39_AmountField.getValue() != null) {
			note36Amt = note36Amt.subtract((BigDecimal) note39_AmountField.getValue());
		}
		if (note40_AmountField.getValue() != null) {
			note36Amt = note36Amt.subtract((BigDecimal) note40_AmountField.getValue());
		}
		note36_AmountField.setValue(note36Amt);

		// 37 Net Payable Supplementary Duty for the Tax Period after Adjusted with
		// Closing Balance and balance of form 18.6 [36-(53+57)]
		BigDecimal note37Amt = Env.ZERO;
		if (note36_AmountField.getValue() != null) {
			note37Amt = note37Amt.add((BigDecimal) note36_AmountField.getValue());
		}
		if (note53_AmountField.getValue() != null) {
			note37Amt = note37Amt.subtract((BigDecimal) note53_AmountField.getValue());
		}
		if (note57_AmountField.getValue() != null) {
			note37Amt = note37Amt.subtract((BigDecimal) note57_AmountField.getValue());
		}
		note37_AmountField.setValue(note37Amt);

		// 50 Net payable VAT for treasury deposit ( 35+41+43+44)
		BigDecimal note50Amt = Env.ZERO;
		if (note35_AmountField.getValue() != null) {
			note50Amt = note50Amt.add((BigDecimal) note35_AmountField.getValue());
		}
		if (note41_AmountField.getValue() != null) {
			note50Amt = note50Amt.add((BigDecimal) note41_AmountField.getValue());
		}
		if (note43_AmountField.getValue() != null) {
			note50Amt = note50Amt.add((BigDecimal) note43_AmountField.getValue());
		}
		if (note44_AmountField.getValue() != null) {
			note50Amt = note50Amt.add((BigDecimal) note44_AmountField.getValue());
		}
		note50_AmountField.setValue(note50Amt);

		// 51 Net payable SD for treasury deposit ( 37+42)
		BigDecimal note51Amt = Env.ZERO;
		if (note37_AmountField.getValue() != null) {
			note51Amt = note51Amt.add((BigDecimal) note37_AmountField.getValue());
		}
		if (note42_AmountField.getValue() != null) {
			note51Amt = note51Amt.add((BigDecimal) note42_AmountField.getValue());
		}
		note51_AmountField.setValue(note51Amt);
		// 65 Closing Balance (VAT) [58 - (50 + 67) + The refund amount not approved]
		BigDecimal note65Amt = Env.ZERO;
		if (note58_AmountField.getValue() != null) {
			note65Amt = note65Amt.add((BigDecimal) note58_AmountField.getValue());
		}
		if (note50_AmountField.getValue() != null) {
			note65Amt = note65Amt.subtract((BigDecimal) note50_AmountField.getValue());
		}
		if (note67_AmountField.getValue() != null) {
			note65Amt = note65Amt.subtract((BigDecimal) note67_AmountField.getValue());
		}
		// The refund amount not approved (remaining)

		note65_AmountField.setValue(note65Amt);

		// 66 Closing Balance (SD) [59 - (51 + 68) + The refund amount not approved]
		BigDecimal note66Amt = Env.ZERO;
		if (note59_AmountField.getValue() != null) {
			note66Amt = note66Amt.add((BigDecimal) note59_AmountField.getValue());
		}
		if (note51_AmountField.getValue() != null) {
			note66Amt = note66Amt.subtract((BigDecimal) note51_AmountField.getValue());
		}
		if (note68_AmountField.getValue() != null) {
			note66Amt = note66Amt.subtract((BigDecimal) note68_AmountField.getValue());
		}
		// The refund amount not approved (remaining)

		note66_AmountField.setValue(note66Amt);
	}

	private void updateAdjustmentData() {
		if (AdjustmentDataList.size() > 0) {
			for (int i = 0; i < AdjustmentDataList.size(); i++) {
				Vector noteLine = (Vector) AdjustmentDataList.get(i);
				int noteNo = (Integer) noteLine.get(0);
				BigDecimal value = (BigDecimal) noteLine.get(1);

				if (noteNo == 27) {
					note27_VATField.setValue(value);
				}
				if (noteNo == 32) {
					note32_VATField.setValue(value);
				}
				if (noteNo == 38) {
					note38_AmountField.setValue(value);
				}
				if (noteNo == 39) {
					note39_AmountField.setValue(value);
				}
				if (noteNo == 40) {
					note40_AmountField.setValue(value);
				}
				if (noteNo == 41) {
					note41_AmountField.setValue(value);
				}
				if (noteNo == 42) {
					note42_AmountField.setValue(value);
				}
				if (noteNo == 43) {
					note43_AmountField.setValue(value);
				}
				if (noteNo == 44) {
					note44_AmountField.setValue(value);
				}
				if (noteNo == 45) {
					note45_AmountField.setValue(value);
				}
				if (noteNo == 46) {
					note46_AmountField.setValue(value);
				}
				if (noteNo == 47) {
					note47_AmountField.setValue(value);
				}
				if (noteNo == 48) {
					note48_AmountField.setValue(value);
				}
				if (noteNo == 49) {
					note49_AmountField.setValue(value);
				}
				if (noteNo == 67) {
					note67_AmountField.setValue(value);
				}
				if (noteNo == 68) {
					note68_AmountField.setValue(value);
				}
			}
		}
	}

	private void updateInvoiceData() {

		BigDecimal note9_value = Env.ZERO;
		BigDecimal note9_vatAmt = Env.ZERO;
		BigDecimal note9_sdAmt = Env.ZERO;

		BigDecimal note23_value = Env.ZERO;
		BigDecimal note23_vatAmt = Env.ZERO;

		if (invoiceDataList.size() > 0) {
			for (int i = 0; i < invoiceDataList.size(); i++) {
				Vector noteLine = (Vector) invoiceDataList.get(i);
				int noteNo = (Integer) noteLine.get(0);
				BigDecimal value = (BigDecimal) noteLine.get(1);
				BigDecimal vatamt = (BigDecimal) noteLine.get(2);
				BigDecimal sdAmt = (BigDecimal) noteLine.get(3);

				// part 3
				if (noteNo == 1) {
					note1_valueField.setValue(value);
					note1_VATField.setValue(vatamt);
					note1_SDField.setValue(sdAmt);
				}

				if (noteNo == 2) {
					note2_valueField.setValue(value);
					note2_VATField.setValue(vatamt);
					note2_SDField.setValue(sdAmt);
				}

				if (noteNo == 3) {
					note3_valueField.setValue(value);
					note3_VATField.setValue(vatamt);
					note3_SDField.setValue(sdAmt);
				}

				if (noteNo == 4) {
					note4_valueField.setValue(value);
					note4_VATField.setValue(vatamt);
					note4_SDField.setValue(sdAmt);
				}

				if (noteNo == 5) {
					note5_valueField.setValue(value);
					note5_VATField.setValue(vatamt);
					note5_SDField.setValue(sdAmt);
				}

				if (noteNo == 6) {
					note6_valueField.setValue(value);
					note6_VATField.setValue(vatamt);
					note6_SDField.setValue(sdAmt);
				}

				if (noteNo == 7) {
					note7_valueField.setValue(value);
					note7_VATField.setValue(vatamt);
					note7_SDField.setValue(sdAmt);
				}

				if (noteNo == 8) {
					note8_valueField.setValue(value);
					note8_VATField.setValue(vatamt);
					note8_SDField.setValue(sdAmt);
				}

				if (noteNo >= 1 && noteNo <= 8) {
					note9_value = note9_value.add(value);
					note9_vatAmt = note9_vatAmt.add(vatamt);
					note9_sdAmt = note9_sdAmt.add(sdAmt);
				}

				// part 4
				if (noteNo == 10) {
					note10_valueField.setValue(value);
					note10_VATField.setValue(vatamt);
				}

				if (noteNo == 11) {
					note11_valueField.setValue(value);
					note11_VATField.setValue(vatamt);
				}

				if (noteNo == 12) {
					note12_valueField.setValue(value);
					note12_VATField.setValue(vatamt);
				}

				if (noteNo == 13) {
					note13_valueField.setValue(value);
					note13_VATField.setValue(vatamt);
				}

				if (noteNo == 14) {
					note14_valueField.setValue(value);
					note14_VATField.setValue(vatamt);
				}

				if (noteNo == 15) {
					note15_valueField.setValue(value);
					note15_VATField.setValue(vatamt);
				}

				if (noteNo == 16) {
					note16_valueField.setValue(value);
					note16_VATField.setValue(vatamt);
				}

				if (noteNo == 17) {
					note17_valueField.setValue(value);
					note17_VATField.setValue(vatamt);
				}

				if (noteNo == 18) {
					note18_valueField.setValue(value);
					note18_VATField.setValue(vatamt);
				}

				if (noteNo == 19) {
					note19_valueField.setValue(value);
					note19_VATField.setValue(vatamt);
				}

				if (noteNo == 20) {
					note20_valueField.setValue(value);
					note20_VATField.setValue(vatamt);
				}

				if (noteNo == 21) {
					note21_valueField.setValue(value);
					note21_VATField.setValue(vatamt);
				}

				if (noteNo == 22) {
					note22_valueField.setValue(value);
					note22_VATField.setValue(vatamt);
				}

				if (noteNo >= 10 && noteNo <= 22) {
					note23_value = note23_value.add(value);
					note23_vatAmt = note23_vatAmt.add(vatamt);
				}

				// Issuance of Debit Note
				if (noteNo == 26) {
					note26_VATField.setValue(vatamt);
				}

				// Issuance of Credit Note
				if (noteNo == 31) {
					note31_VATField.setValue(vatamt);
				}

			}

			// note 9
			note9_valueField.setValue(note9_value);
			note9_VATField.setValue(note9_vatAmt);
			note9_SDField.setValue(note9_sdAmt);

			// note 23
			note23_valueField.setValue(note23_value);
			note23_VATField.setValue(note23_vatAmt);

			note30_VATField.setValue(note30_VAT);

		}
	}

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

			if (C_Period_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select Period");
				isEntered = false;
				return;
			}

			if (T_ReturnFormData_ID > 0) {
				X_T_ReturnFormData rd = new X_T_ReturnFormData(Env.getCtx(), T_ReturnFormData_ID, null);
				if (rd.isSubmitted()) {
					FDialog.error(m_WindowNo, form, "Error", "Recod already Submitted.");
					isEntered = false;
					return;
				}
			}

			// checking
			String givenMovementList_msg = "<b><font size=1>Confirm Movement Qty.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>"
					+ "<td BGCOLOR='#87AFC7'><font size=1>Attribute Set Instance</font></td>"
					+ "<td BGCOLOR='#33ccff'><font size=1>AvlQty</font></td>"
					+ "<td BGCOLOR='#33FFCC'><font size=1>IssueQty</font></td>" + "</tr>";

			// if no row selected
			boolean isAtLeastOneSelected = true; // false;
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				isEntered = false;// 29 July 09
				return;
			}

			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>";

			givenMovementList_msg = "Do you want to save for " + pr.getName() + " ? ";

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
			// e1.printStackTrace();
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

		Object locatorFieldvalue = null;

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)
				&& (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)) {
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
		save_ReturnData();
		// return isSave;
	} // cmd_save

	private int T_ReturnFormData_ID = 0;

	private void save_ReturnData() throws Exception {

		// get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis());
		// Organization
		Object orgFieldvalue = null;
		orgFieldvalue = orgField.getValue();
		int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();

		// Description
		String description = "";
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

				X_T_ReturnFormData rd = new X_T_ReturnFormData(Env.getCtx(), T_ReturnFormData_ID, get_TrxName());
				rd.setAD_Org_ID(AD_Org_ID);

				if (BINField.getValue() != null)
					rd.setTaxID(BINField.getValue());
				if (TaxpayerNameField.getValue() != null)
					rd.setTaxpayer(TaxpayerNameField.getValue());
				if (TaxpayerAddressField.getValue() != null)
					rd.setAddress(TaxpayerAddressField.getValue());
				if (OwnershipTypeField.getValue() != null)
					rd.setReference(OwnershipTypeField.getValue());
				if (EconomicActivityField.getValue() != null)
					rd.setEconomicActivity(EconomicActivityField.getValue());

				// part 2
				rd.setC_Period_ID(C_Period_ID);

				if (MainReturnfield.isSelected())
					rd.setReturnType("MR");
				if (LateReturnfield.isSelected())
					rd.setReturnType("LR");
				if (AmendedReturnfield.isSelected())
					rd.setReturnType("AR");
				if (AlternativeReturnfield.isSelected())
					rd.setReturnType("FR");
				if (AnyActivitiesfield.isSelected())
					rd.setAnyActivity(AnyActivitiesfield.isSelected());

				Timestamp dateSubmit = (Timestamp) SubmissionDatefield.getValue();
				rd.setDateTrx(dateSubmit);

				// part 3
				if (note1_valueField.getValue() != null)
					rd.setNote1_Value((BigDecimal) note1_valueField.getValue());
				if (note1_SDField.getValue() != null)
					rd.setNote1_SD((BigDecimal) note1_SDField.getValue());
				if (note1_VATField.getValue() != null)
					rd.setNote1_VAT((BigDecimal) note1_VATField.getValue());

				if (note2_valueField.getValue() != null)
					rd.setNote2_Value((BigDecimal) note2_valueField.getValue());
				if (note2_SDField.getValue() != null)
					rd.setNote2_SD((BigDecimal) note2_SDField.getValue());
				if (note2_VATField.getValue() != null)
					rd.setNote2_VAT((BigDecimal) note2_VATField.getValue());

				if (note3_valueField.getValue() != null)
					rd.setNote3_Value((BigDecimal) note3_valueField.getValue());
				if (note3_SDField.getValue() != null)
					rd.setNote3_SD((BigDecimal) note3_SDField.getValue());
				if (note3_VATField.getValue() != null)
					rd.setNote3_VAT((BigDecimal) note3_VATField.getValue());

				if (note4_valueField.getValue() != null)
					rd.setNote4_Value((BigDecimal) note4_valueField.getValue());
				if (note4_SDField.getValue() != null)
					rd.setNote4_SD((BigDecimal) note4_SDField.getValue());
				if (note4_VATField.getValue() != null)
					rd.setNote4_VAT((BigDecimal) note4_VATField.getValue());

				if (note5_valueField.getValue() != null)
					rd.setNote5_Value((BigDecimal) note5_valueField.getValue());
				if (note5_SDField.getValue() != null)
					rd.setNote5_SD((BigDecimal) note5_SDField.getValue());
				if (note5_VATField.getValue() != null)
					rd.setNote5_VAT((BigDecimal) note5_VATField.getValue());

				if (note6_valueField.getValue() != null)
					rd.setNote6_Value((BigDecimal) note6_valueField.getValue());
				if (note6_SDField.getValue() != null)
					rd.setNote6_SD((BigDecimal) note6_SDField.getValue());
				if (note6_VATField.getValue() != null)
					rd.setNote6_VAT((BigDecimal) note6_VATField.getValue());

				if (note7_valueField.getValue() != null)
					rd.setNote7_Value((BigDecimal) note7_valueField.getValue());
				if (note7_SDField.getValue() != null)
					rd.setNote7_SD((BigDecimal) note7_SDField.getValue());
				if (note7_VATField.getValue() != null)
					rd.setNote7_VAT((BigDecimal) note7_VATField.getValue());

				if (note8_valueField.getValue() != null)
					rd.setNote8_Value((BigDecimal) note8_valueField.getValue());
				if (note8_SDField.getValue() != null)
					rd.setNote8_SD((BigDecimal) note8_SDField.getValue());
				if (note8_VATField.getValue() != null)
					rd.setNote8_VAT((BigDecimal) note8_VATField.getValue());

				if (note9_valueField.getValue() != null)
					rd.setNote9_Value((BigDecimal) note9_valueField.getValue());
				if (note9_SDField.getValue() != null)
					rd.setNote9_SD((BigDecimal) note9_SDField.getValue());
				if (note9_VATField.getValue() != null)
					rd.setNote9_VAT((BigDecimal) note9_VATField.getValue());

				// part 4
				if (note10_valueField.getValue() != null)
					rd.setNote10_Value((BigDecimal) note10_valueField.getValue());
				if (note10_VATField.getValue() != null)
					rd.setNote10_VAT((BigDecimal) note10_VATField.getValue());

				if (note11_valueField.getValue() != null)
					rd.setNote11_Value((BigDecimal) note11_valueField.getValue());
				if (note11_VATField.getValue() != null)
					rd.setNote11_VAT((BigDecimal) note11_VATField.getValue());

				if (note12_valueField.getValue() != null)
					rd.setNote12_Value((BigDecimal) note12_valueField.getValue());
				if (note12_VATField.getValue() != null)
					rd.setNote12_VAT((BigDecimal) note12_VATField.getValue());

				if (note13_valueField.getValue() != null)
					rd.setNote13_Value((BigDecimal) note13_valueField.getValue());
				if (note13_VATField.getValue() != null)
					rd.setNote13_VAT((BigDecimal) note13_VATField.getValue());

				if (note14_valueField.getValue() != null)
					rd.setNote14_Value((BigDecimal) note14_valueField.getValue());
				if (note14_VATField.getValue() != null)
					rd.setNote14_VAT((BigDecimal) note14_VATField.getValue());

				if (note15_valueField.getValue() != null)
					rd.setNote15_Value((BigDecimal) note15_valueField.getValue());
				if (note15_VATField.getValue() != null)
					rd.setNote15_VAT((BigDecimal) note15_VATField.getValue());

				if (note16_valueField.getValue() != null)
					rd.setNote16_Value((BigDecimal) note16_valueField.getValue());
				if (note16_VATField.getValue() != null)
					rd.setNote16_VAT((BigDecimal) note16_VATField.getValue());

				if (note17_valueField.getValue() != null)
					rd.setNote17_Value((BigDecimal) note17_valueField.getValue());
				if (note17_VATField.getValue() != null)
					rd.setNote17_VAT((BigDecimal) note17_VATField.getValue());

				if (note18_valueField.getValue() != null)
					rd.setNote18_Value((BigDecimal) note18_valueField.getValue());
				if (note18_VATField.getValue() != null)
					rd.setNote18_VAT((BigDecimal) note18_VATField.getValue());

				if (note19_valueField.getValue() != null)
					rd.setNote19_Value((BigDecimal) note19_valueField.getValue());
				if (note19_VATField.getValue() != null)
					rd.setNote19_VAT((BigDecimal) note19_VATField.getValue());

				if (note20_valueField.getValue() != null)
					rd.setNote20_Value((BigDecimal) note20_valueField.getValue());
				if (note20_VATField.getValue() != null)
					rd.setNote20_VAT((BigDecimal) note20_VATField.getValue());

				if (note21_valueField.getValue() != null)
					rd.setNote21_Value((BigDecimal) note21_valueField.getValue());
				if (note21_VATField.getValue() != null)
					rd.setNote21_VAT((BigDecimal) note21_VATField.getValue());

				if (note22_valueField.getValue() != null)
					rd.setNote22_Value((BigDecimal) note22_valueField.getValue());
				if (note22_VATField.getValue() != null)
					rd.setNote22_VAT((BigDecimal) note22_VATField.getValue());

				if (note23_valueField.getValue() != null)
					rd.setNote23_Value((BigDecimal) note23_valueField.getValue());
				if (note23_VATField.getValue() != null)
					rd.setNote23_VAT((BigDecimal) note23_VATField.getValue());

				if (note24_VATField.getValue() != null)
					rd.setNote24_VAT((BigDecimal) note24_VATField.getValue());
				if (note25_VATField.getValue() != null)
					rd.setNote25_VAT((BigDecimal) note25_VATField.getValue());
				if (note26_VATField.getValue() != null)
					rd.setNote26_VAT((BigDecimal) note26_VATField.getValue());
				if (note27_VATField.getValue() != null)
					rd.setNote27_VAT((BigDecimal) note27_VATField.getValue());
				if (note28_VATField.getValue() != null)
					rd.setNote28_VAT((BigDecimal) note28_VATField.getValue());
				if (note29_VATField.getValue() != null)
					rd.setNote29_VAT((BigDecimal) note29_VATField.getValue());
				if (note30_VATField.getValue() != null)
					rd.setNote30_VAT((BigDecimal) note30_VATField.getValue());
				if (note31_VATField.getValue() != null)
					rd.setNote31_VAT((BigDecimal) note31_VATField.getValue());
				if (note32_VATField.getValue() != null)
					rd.setNote32_VAT((BigDecimal) note32_VATField.getValue());
				if (note33_VATField.getValue() != null)
					rd.setNote33_VAT((BigDecimal) note33_VATField.getValue());

				if (note34_AmountField.getValue() != null)
					rd.setNote34_Amount((BigDecimal) note34_AmountField.getValue());
				if (note35_AmountField.getValue() != null)
					rd.setNote35_Amount((BigDecimal) note35_AmountField.getValue());

				if (note36_AmountField.getValue() != null)
					rd.setNote36_Amount((BigDecimal) note36_AmountField.getValue());

				if (note37_AmountField.getValue() != null)
					rd.setNote37_Amount((BigDecimal) note37_AmountField.getValue());

				if (note38_AmountField.getValue() != null)
					rd.setNote38_Amount((BigDecimal) note38_AmountField.getValue());

				if (note39_AmountField.getValue() != null)
					rd.setNote39_Amount((BigDecimal) note39_AmountField.getValue());

				if (note40_AmountField.getValue() != null)
					rd.setNote40_Amount((BigDecimal) note40_AmountField.getValue());

				if (note41_AmountField.getValue() != null)
					rd.setNote41_Amount((BigDecimal) note41_AmountField.getValue());

				if (note42_AmountField.getValue() != null)
					rd.setNote42_Amount((BigDecimal) note42_AmountField.getValue());

				if (note43_AmountField.getValue() != null)
					rd.setNote43_Amount((BigDecimal) note43_AmountField.getValue());

				if (note44_AmountField.getValue() != null)
					rd.setNote44_Amount((BigDecimal) note44_AmountField.getValue());

				if (note45_AmountField.getValue() != null)
					rd.setNote45_Amount((BigDecimal) note45_AmountField.getValue());

				if (note46_AmountField.getValue() != null)
					rd.setNote46_Amount((BigDecimal) note46_AmountField.getValue());

				if (note47_AmountField.getValue() != null)
					rd.setNote47_Amount((BigDecimal) note47_AmountField.getValue());

				if (note48_AmountField.getValue() != null)
					rd.setNote48_Amount((BigDecimal) note48_AmountField.getValue());

				if (note49_AmountField.getValue() != null)
					rd.setNote49_Amount((BigDecimal) note49_AmountField.getValue());

				if (note50_AmountField.getValue() != null)
					rd.setNote50_Amount((BigDecimal) note50_AmountField.getValue());

				if (note51_AmountField.getValue() != null)
					rd.setNote51_Amount((BigDecimal) note51_AmountField.getValue());

				if (note52_AmountField.getValue() != null)
					rd.setNote52_Amount((BigDecimal) note52_AmountField.getValue());

				if (note53_AmountField.getValue() != null)
					rd.setNote53_Amount((BigDecimal) note53_AmountField.getValue());

				if (note54_AmountField.getValue() != null)
					rd.setNote54_Amount((BigDecimal) note54_AmountField.getValue());

				if (note55_AmountField.getValue() != null)
					rd.setNote55_Amount((BigDecimal) note55_AmountField.getValue());

				if (note56_AmountField.getValue() != null)
					rd.setNote56_Amount((BigDecimal) note56_AmountField.getValue());

				if (note57_AmountField.getValue() != null)
					rd.setNote57_Amount((BigDecimal) note57_AmountField.getValue());

				if (note58_AmountField.getValue() != null)
					rd.setNote58_Amount((BigDecimal) note58_AmountField.getValue());

				if (note59_AmountField.getValue() != null)
					rd.setNote59_Amount((BigDecimal) note59_AmountField.getValue());

				if (note60_AmountField.getValue() != null)
					rd.setNote60_Amount((BigDecimal) note60_AmountField.getValue());

				if (note61_AmountField.getValue() != null)
					rd.setNote61_Amount((BigDecimal) note61_AmountField.getValue());

				if (note62_AmountField.getValue() != null)
					rd.setNote62_Amount((BigDecimal) note62_AmountField.getValue());

				if (note63_AmountField.getValue() != null)
					rd.setNote63_Amount((BigDecimal) note63_AmountField.getValue());

				if (note64_AmountField.getValue() != null)
					rd.setNote64_Amount((BigDecimal) note64_AmountField.getValue());

				if (note65_AmountField.getValue() != null)
					rd.setNote65_Amount((BigDecimal) note65_AmountField.getValue());

				if (note66_AmountField.getValue() != null)
					rd.setNote66_Amount((BigDecimal) note66_AmountField.getValue());

				if (note67_AmountField.getValue() != null)
					rd.setNote67_Amount((BigDecimal) note67_AmountField.getValue());

				if (note68_AmountField.getValue() != null)
					rd.setNote68_Amount((BigDecimal) note68_AmountField.getValue());

				// account code
				if (note58_AccountCodeField.getValue() != null) {
					rd.setNote58_AccountCode("" + note58_AccountCodeField.getValue());
				}
				if (note59_AccountCodeField.getValue() != null) {
					rd.setNote59_AccountCode("" + note59_AccountCodeField.getValue());
				}
				if (note60_AccountCodeField.getValue() != null) {
					rd.setNote60_AccountCode("" + note60_AccountCodeField.getValue());
				}
				if (note61_AccountCodeField.getValue() != null) {
					rd.setNote61_AccountCode("" + note61_AccountCodeField.getValue());
				}
				if (note62_AccountCodeField.getValue() != null) {
					rd.setNote62_AccountCode("" + note62_AccountCodeField.getValue());
				}
				if (note63_AccountCodeField.getValue() != null) {
					rd.setNote63_AccountCode("" + note63_AccountCodeField.getValue());
				}
				if (note64_AccountCodeField.getValue() != null) {
					rd.setNote64_AccountCode("" + note64_AccountCodeField.getValue());
				}
				//

				rd.setIsRefund(refundClosingBalanceField.isSelected());

				if (NameField.getValue() != null)
					rd.setName(NameField.getValue());
				if (DesignationField.getValue() != null)
					rd.setDesignation(DesignationField.getValue());
				if (MobileNumberField.getValue() != null)
					rd.setPhone(MobileNumberField.getValue());
				if (NID_PassportNoField.getValue() != null)
					rd.setPOReference(NID_PassportNoField.getValue());
				if (EmailField.getValue() != null)
					rd.setEMail(EmailField.getValue());

				// save
				if (!rd.save()) {
					isCommit = false;
					info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				}
				// commit.........
				if (isCommit) {
					trx.commit();
					isSave = true;
					info = info + "Record Saved.";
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

		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}

			pr = null;
			if (C_Period_ID > 0) {
				pr = new MPeriod(Env.getCtx(), C_Period_ID, null);
				getExistingRecord(pr);
			}
			addPartData();
		}
	} // vetoableChange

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
		Timestamp DateTrx = new Timestamp(System.currentTimeMillis()); // (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";

		}
		return isPeriodOpen;
	}

	/*
	 * @date 17 June 09
	 */
	public int getStatusID() {
		return statusID;
	}

	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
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

	private void showInvGeneral(int noteNo) {

		String infoWindowName = "Invoice General Info";
		if (noteNo == 3 || noteNo == 4 || noteNo == 5 || noteNo == 7 || noteNo == 10 || noteNo == 12 || noteNo == 14
				|| noteNo == 18 || noteNo == 19 || noteNo == 20 || noteNo == 21) {
			infoWindowName = "Invoice General Info";
			if (language == 1)
				infoWindowName = "Invoice General Info Bangla";
		} else {
			infoWindowName = "Invoice Bill Info";
			if (language == 1)
				infoWindowName = "Invoice Bill Info Bangla";
		}

		String sql = "select AD_InfoWindow_ID from AD_InfoWindow where name = '" + infoWindowName + "' ";
		int rec_ID = DB.getSQLValue(null, sql);

		String sqlWhere = "cil.noteno = " + noteNo + " and cil.isActive = 'Y' and ci.docstatus in ('CO', 'CL')\n"
				+ " and ci.AD_Org_ID =  " + AD_Org_ID 
				+ " and case when ci.issotrx ='N' then  "
				+ " 	cil.ITCDate::date between '" + pr.getStartDate()+ "'::date and '" + pr.getEndDate() + " '::date	"
				+ " else ci.dateacct::date between '" + pr.getStartDate()+ "'::date and '" + pr.getEndDate() + " '::date"
						+ " end 	"
				;
		InfoDataWindow info = new InfoDataWindow(m_WindowNo, "C_Invoice", "C_Invoice_ID", "", true, sqlWhere, rec_ID);
		showInfo(info);
	}

	private void showVDSByReceiver(int noteNo) {

		String infoWindowName = "VDS By Receiver Info";
		if (language == 1)
			infoWindowName = "VDS By Receiver Info Bangla";

		String sql = "select AD_InfoWindow_ID from AD_InfoWindow where name = '" + infoWindowName + "' ";
		int rec_ID = DB.getSQLValue(null, sql);

		String sqlWhere = "tp.noteno =  " + noteNo + " and tp.isActive = 'Y' and tp.docstatus in ('CO', 'CL')\n"
				+ " and tp.AD_Org_ID =  " + AD_Org_ID + " and tp.dateAcct::date between '" + pr.getStartDate()+ "'::date and '" + pr.getEndDate() + " '::date	";
		InfoDataWindow info = new InfoDataWindow(m_WindowNo, "T_PaymentInovice", "T_PaymentInovice_ID", "", true, sqlWhere, rec_ID);
		showInfo(info);
	}

	private void showVDSByDeliver(int noteNo) {

		String infoWindowName = "VDS By Deliver Info";
		if (language == 1)
			infoWindowName = "VDS By Deliver Info Bangla";

		String sql = "select AD_InfoWindow_ID from AD_InfoWindow where name = '" + infoWindowName + "' ";
		int rec_ID = DB.getSQLValue(null, sql);

		String sqlWhere = "tv.noteno =  " + noteNo + " and tv.isActive = 'Y' " //and tv.docstatus in ('CO', 'CL')\n"
				+ " and tv.AD_Org_ID =  " + AD_Org_ID + " and tv.dateAcct::date between '" + pr.getStartDate()+ "'::date and '" + pr.getEndDate() + " '::date	";
		InfoDataWindow info = new InfoDataWindow(m_WindowNo, "T_VDS", "T_VDS_ID", "", true, sqlWhere, rec_ID);
		showInfo(info);
	}
	
	private void showATData(int noteNo) {

		String infoWindowName = "AT Data Info";
		if (language == 1)
			infoWindowName = "AT Data Info Bangla";

		String sql = "select AD_InfoWindow_ID from AD_InfoWindow where name = '" + infoWindowName + "' ";
		int rec_ID = DB.getSQLValue(null, sql);

		String sqlWhere = "  ci.isActive = 'Y' and ci.docstatus in ('CO', 'CL')\n"
				+ " and ci.AD_Org_ID =  " + AD_Org_ID + " and ci.dateAcct::date between '" + pr.getStartDate()+ "'::date and '" + pr.getEndDate() + " '::date	"
						+ " and coalesce (ci2.advancetaxamt, 0) > 0 ";
		InfoDataWindow info = new InfoDataWindow(m_WindowNo, "C_Invoice", "C_Invoice_ID", "", true, sqlWhere, rec_ID);
		showInfo(info);			
	}
	
	private void showTreasuryData(int noteNo) {

		String infoWindowName = "Treasury Info";
		if (language == 1)
			infoWindowName = "Treasury Info Bangla";

		String sql = "select AD_InfoWindow_ID from AD_InfoWindow where name = '" + infoWindowName + "' ";
		int rec_ID = DB.getSQLValue(null, sql);

		String sqlWhere = "tp.noteno =  " + noteNo + " and tp.isActive = 'Y' and tp.docstatus in ('CO', 'CL')\n"
				+ " and tp.AD_Org_ID =  " + AD_Org_ID + " and tp.datetrx::date between '" + pr.getStartDate()+ "'::date and '" + pr.getEndDate() + " '::date	";
		InfoDataWindow info = new InfoDataWindow(m_WindowNo, "T_PaymentInovice", "T_PaymentInovice_ID", "", true, sqlWhere, rec_ID,true);
		showInfo(info);
		Events.echoEvent("onSelectAllRecords", info, null);
	}


	private void showDebitData() {

		String infoWindowName = "Debit Info";
		if (language == 1)
			infoWindowName = "Debit Info Bangla";

		String sql = "select AD_InfoWindow_ID from AD_InfoWindow where name = '" + infoWindowName + "' ";
		int rec_ID = DB.getSQLValue(null, sql);

		String sqlWhere = "  m.isActive = 'Y' and m.docstatus in ('CO', 'CL')\n"
						+ " and m.AD_Org_ID =  " + AD_Org_ID + " and m.dateinvoiced::date between '" + pr.getStartDate()+ "'::date and '" + pr.getEndDate() + " '::date	"
						+ " and ml.noteno in (26) "
						+ "	and ml.noteref_invoiceline_id is not null and m.isdebitnote='Y' ";
		InfoDataWindow info = new InfoDataWindow(m_WindowNo, "C_Invoice", "C_Invoice_ID", "", true, sqlWhere, rec_ID);
		showInfo(info);			
	}

	private void showCreditData() {

		String infoWindowName = "Credit Info";
		if (language == 1)
			infoWindowName = "Credit Info Bangla";

		String sql = "select AD_InfoWindow_ID from AD_InfoWindow where name = '" + infoWindowName + "' ";
		int rec_ID = DB.getSQLValue(null, sql);

		String sqlWhere = "  m.isActive = 'Y' and m.docstatus in ('CO', 'CL')\n"
						+ " and m.AD_Org_ID =  " + AD_Org_ID + " and m.dateinvoiced::date between '" + pr.getStartDate()+ "'::date and '" + pr.getEndDate() + " '::date	"
						+ " and ml.noteno in (31) "
						+ "	and ml.noteref_invoiceline_id is not null and m.isdebitnote='N' ";
		InfoDataWindow info = new InfoDataWindow(m_WindowNo, "C_Invoice", "C_Invoice_ID", "", true, sqlWhere, rec_ID);
		showInfo(info);			
	}

	private void showInfo(InfoDataWindow info) {
		if (info != null) {
			// load data
			info.setStatusSelected();
			info.onUserQuery();
			AEnv.showWindow(info);
		}
	}

}
