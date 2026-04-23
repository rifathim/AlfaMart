package org.sysnova.hr.webui.apps.form;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.AdempiereWebUI;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Combobox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ReaderInputStream;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.sysnova.hr.model.X_T_HR_Roster;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import java.util.Map;

import org.adempiere.util.Callback;

/*
 * 
 * @Author - Ayesha Siddika Suchi
 * @14Aug2024
 */
public class WImportRosterDuty extends CustomViewFormFactory
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WImportRosterDuty.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	private Groupbox grpSelectProd = new Groupbox();
	Properties ctx = Env.getCtx();
	GridField m_gridField = null;
	Panel parameterPanel = new Panel();
	private int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;
	Row productColRow = null;
	Panel productListPanel = new Panel();
	private String info = "";
	int statusID = 0;
	boolean isSave = false;
	boolean isEntered = false;
	String versionNo = "v 1.4.1 2010/12/21";
	Groupbox employeeDisplayGroupBox = new Groupbox();
	private Grid productgrid = new Grid();
	Rows prows = productgrid.newRows();
	Row topRow = null;
	Panel allProductPanel = new Panel();
	/////////////////////////
	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private Button bFile = new Button();
	private InputStream m_file_istream;
	Label FileName = new Label("File Name");
	Label FileNameField = new Label("");
	private Groupbox grpSelectionPanel = new Groupbox();
	ArrayList line_list = new ArrayList();
	Trx trx = null;
	String trxName = "ImportRosterDuty";

	HashMap empShiftMapDateWise = new HashMap();
	private ArrayList dateList = new ArrayList();
	SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd");

	/////////////////////////////////

	public WImportRosterDuty() {
		log.info("");
		try {
			Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	/**
	 * Dispose
	 */
	public void dispose() {
		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
	}

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
		MLookup orgLookup = MLookupFactory.get(ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 * 
	 * @param order
	 * @param invoice
	 * @param project
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09

		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		// org
		if (AD_Org_ID > 0) {
			// orgField.setReadWrite(false);
			orgField.setValue(AD_Org_ID);
		}

		row1 = rows.newRow();

		row1.appendCellChild(new Label(), 3);

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 2);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		orgLabel.setStyle("font-weight: bold;color:#666699");

		bFile.setLabel(Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile, 2);
		bFile.setStyle("font-weight:bold;color:blue; width:100%;"); // font-size:14px;

		row1.appendCellChild(new Label(), 3);

		confirmPanel.setEnabled("Ok", false);
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		System.out.println("...createmainpanel()...");
		form.getChildren().clear();

		grpSelectionPanel.setStyle("width:100%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpSelectionPanel);

		confirmPanel.setStyle("width:100%;position:absolute; left:0%;top:93%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption("Select Employee");

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);

		enableOK();
	}

	private void enableOK() {
		confirmPanel.setEnabled("Ok", true);
	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (e instanceof UploadEvent) {
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());
			enableOK();
			// invalidate();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		}
	}

	private void processUploadMedia(Media media) {
		if (media == null)
			return;

		if (media.isBinary()) {
			m_file_istream = media.getStreamData();
		} else {
			m_file_istream = new ReaderInputStream(media.getReaderData());
		}

		if (log.isLoggable(Level.CONFIG))
			log.config(media.getName());
		bFile.setLabel(media.getName());
		FileNameField.setValue(media.getName());
		cmd_reloadFile();
	}

	private void cmd_reloadFile() {
		if (m_file_istream == null)
			return;

		line_list.clear();
		try {
			BufferedReader in = new BufferedReader(new InputStreamReader(m_file_istream));

			String s = null;
			String concat = "";

			while ((s = in.readLine()) != null) {
				line_list.add(s);
			}
			in.close();
		} catch (Exception e1) {
			log.log(Level.SEVERE, "", e1);
		}

	}

	void isCheck() throws Exception {
		try {

			if (AD_Org_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Please select Organization");
				return;
			}

			MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);

			String fileName = FileNameField.getValue();
			if (!fileName.endsWith(".csv")) {
				FDialog.error(m_WindowNo, form, "Error",
						"File Should be in CSV Format.Please try to import a csv file with separator coma (,) separator.");
				return;
			}
			// first column , from 2nd row date exists YYYY-MM-DD
			// 2nd column , 1st row employee and from 2nd row shift exists

			empShiftMapDateWise.clear(); // key: Emp_Date; value: shift in array
			dateList.clear();
			String key = "";
			String key1 = "";

			// pick date from list
			String dline = (String) line_list.get(0);
			String[] dlinesplit = dline.split(",");
			String inputString = "";
			Date date = null;
			Timestamp d_timestamp = null;
			for (int i = 1; i < dlinesplit.length; i++) {
				inputString = "";
				date = null;
				d_timestamp = null;

				inputString = dlinesplit[i];
				// System.out.println("date: "+inputString);
				date = inputFormat.parse(inputString);
				d_timestamp = new Timestamp(date.getTime());
				// System.out.println(d_timestamp);
				dateList.add(d_timestamp);
			}
			//
			String empcode = "";
			int emp_ID = 0;
			String sql = "";
			for (int i = 1; i < line_list.size(); i++) {

				System.out.println("i " + i);

				String line = (String) line_list.get(i);
				String[] linesplit = line.split(",");
				key = "";
				empcode = "";
				emp_ID = 0;
				empcode = linesplit[0].trim();

				if (empcode.isEmpty()) {
					continue;
				}

				sql = "select hr_employee_ID from hr_employee hr where hr.value ='" + empcode + "' ";
				emp_ID = DB.getSQLValue(null, sql);

				// pick shift
				int shift_ID = 0;
				int roster_ID = 0;
				for (int j = 1; j < linesplit.length; j++) {
					String shiftlist = linesplit[j].trim();
					if (shiftlist.isEmpty()) {
						continue;
					}

					// split shift by '|' sign
					String shift = "";

					String[] shiftlistArr = shiftlist.split("\\|");
					for (int l = 0; l < shiftlistArr.length; l++) {
						shift = shiftlistArr[l].trim();
						//
						Timestamp r_date = (Timestamp) dateList.get(j - 1);
						key = emp_ID + "_" + r_date;

						shift_ID = 0;
						sql = "select coalesce(t_hr_shift_ID,0) from t_hr_shift thrs where thrs.value ='" + shift + "'" // thrs.value
																														// ='"+shift+"'"
								+ " and thrs.AD_org_ID = " + AD_Org_ID;
						shift_ID = DB.getSQLValue(null, sql);
						if (shift_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error",
									"Invalid Shift for Organization - " + org.getName() + "<br> Emp: " + empcode
											+ ", Date: " + inputFormat.format(r_date) + ", Shift: " + shift);
							return;
						}

						if (shift_ID < 0)
							shift_ID = 0;

						key1 = emp_ID + "_" + r_date + "_" + shift_ID;

						// existing record
						roster_ID = 0;
						sql = "select coalesce(t_hr_roster_ID,0) from t_hr_roster thrs where thrs.date1::date ='"
								+ r_date + "'::date " + " and thrs.hr_employee_id = " + emp_ID;
						roster_ID = DB.getSQLValue(null, sql);
						if (roster_ID < 0)
							roster_ID = 0;

						if (empShiftMapDateWise.containsKey(key)) {
							boolean isFound = false;
							ArrayList shiftList = (ArrayList) empShiftMapDateWise.get(key);

							for (int k = 0; k < shiftList.size(); k++) {
								Vector ln = (Vector) shiftList.get(k);
								int eshift_ID = (Integer) ln.get(1);
								if (eshift_ID == shift_ID) {
									isFound = true;
									break;
								}
							}

							if (isFound) {
								FDialog.error(m_WindowNo, form, "Error",
										"Same shift already exists in list." + "<br> Emp: " + empcode + ", Date: "
												+ inputFormat.format(r_date) + ", Shift: " + shift);
								return;
							}

							Vector ln = new Vector();
							ln.add(roster_ID);
							ln.add(shift_ID);
							shiftList.add(ln);

							empShiftMapDateWise.put(key, shiftList);
						} else {
							ArrayList shiftList = new ArrayList(); // double shift entry
							Vector ln = new Vector();
							ln.add(roster_ID);
							ln.add(shift_ID);
							shiftList.add(ln);
							empShiftMapDateWise.put(key, shiftList);
						}
					}
					// =========================================
				}
			}

			if (empShiftMapDateWise.size() <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been found.Please click on Cancel to exit.");
				return;
			}

			try {
				FDialog.ask(m_WindowNo, form, "",
						"Do u want to save for Organization - <b>" + org.getName() + " </b> ?",
						new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										cmd_save();
									} catch (Exception e) {
										// TODO: handle exception
										return;
									}
								} else {
									return;
								}
							}
						});
			} catch (Exception e) {

			}
		} catch (Exception e) {
			FDialog.error(m_WindowNo, form, "Error", e.getMessage());
			return;
		}
	}

	private void cmd_save() throws Exception {

		try {
			boolean isCommit = true;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.start();
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				int roster_ID = 0;
				// save
				Set entrie = empShiftMapDateWise.entrySet();
				Iterator it1 = entrie.iterator();
				while (it1.hasNext()) {

					Map.Entry entry1 = (Map.Entry) it1.next();
					String key = (String) entry1.getKey();
					String keySplit[] = key.split("_");
					int emp_ID = Integer.valueOf(keySplit[0]);
					Timestamp date_r = Timestamp.valueOf(keySplit[1]);
					ArrayList shiftList = (ArrayList) entry1.getValue();

					for (int i = 0; i < shiftList.size(); i++) {
						Vector ln = (Vector) shiftList.get(i);
						int eroster_ID = (Integer) ln.get(0);
						int eshift_ID = (Integer) ln.get(1);

						if (eshift_ID <= 0) {
							// delete existing record
							String sql = "select 1 FROM  T_HR_Roster  Where hr_employee_id = " + emp_ID
									+ " And  date1::date = '" + date_r + "'::date  ";
							int exist_rec_ID = DB.getSQLValue(get_TrxName(), sql);

							if (exist_rec_ID > 0) {
								sql = "DELETE FROM  T_HR_Roster  Where hr_employee_id = " + emp_ID
										+ " And  date1::date = '" + date_r + "'::date  ";
								int no = DB.executeUpdateEx(sql, get_TrxName());
								if (no <= 0) {
									isCommit = false;
									info = info + "Roster is not saved !!";
								}
							}
						} else {
							X_T_HR_Roster hrRoster = new X_T_HR_Roster(Env.getCtx(), eroster_ID, get_TrxName());
							hrRoster.setDate1(date_r);
							hrRoster.setHR_Employee_ID(emp_ID);
							hrRoster.setT_HR_Shift_ID(eshift_ID);

							boolean isSave = hrRoster.save();
							if (!isSave) {
								isCommit = false;
								info = info + "Roster is not saved !!";
							}
						}
					}
				}

				if (isCommit = true) {
					trx.commit();
					SessionManager.getAppDesktop().closeActiveWindow();
					info = "<font color=blue face=verdana>Records saved Successfully.</font><br><font size=2 face=verdana>"
							+ info + "</n>";
					FDialog.info(m_WindowNo, form, " " + info + " .");
				} else {
					System.out.println(" is not saved");
					info = "<font color=red>Error :Not Saved.Plese Give entry Again.</font>";
					isSave = false;
					try {
						trx.rollback();
						FDialog.info(m_WindowNo, form, "Records not saved.Please try Again. <br>" + info);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
				}
			}
		} catch (Exception e) {
			info = "<font color=red>Error :Not Saved.Plese Give entry Again.</font>";
			isSave = false;
			System.out.println("Excep" + e.getMessage());
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("trx1 Rollback Excep" + e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");
		} finally {
			if (trx != null) {
				trx.close();
				set_TrxName(null);
			}
		}
	}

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
		else if (source instanceof Radio)
			retValue = ((Radio) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	} // isSelected

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */

	private void displayProduct() {

		grpSelectProd.getChildren().clear();
		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();
		allProductPanel.getChildren().clear();
		grpSelectProd.appendChild(allProductPanel);
		allProductPanel.appendChild(productgrid);
		allProductPanel.setStyle("height:90%; width:98%;  position:absolute;  overflow:auto");
		employeeDisplayPanel();

		/*
		 * productList = getParameterArrayList; for (int i = 0; i < productList.size();
		 * i++) { ArrayList productLine1 = (ArrayList) productList.get(i);
		 * employeeDisplay(productLine1); }
		 */
	}

	private void employeeDisplayPanel() {
		topRow = prows.newRow();
	}

	ArrayList allRowsArrayList = new ArrayList();
	ArrayList allEmployeesArrayList = new ArrayList();

	private void employeeDisplay(ArrayList productLine) {
		topRow = prows.newRow();
	}

	private boolean isPeriodOpen() throws Exception {
		Timestamp DateTrx = null;// (Timestamp) dateFieldFrom.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialProduction)) {
			return false;
		} else
			return true;
	}

	String dayString = null;
	Date date = null;
	Date date2 = null;
	SimpleDateFormat myDateFormat = null;

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
		}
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

	public ADForm getForm() {
		return form;

	}
}
