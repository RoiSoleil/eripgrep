package org.eclipse.eripgrep.ui;

import static org.eclipse.eripgrep.utils.PreferenceConstantes.*;

import org.eclipse.core.runtime.preferences.InstanceScope;
import org.eclipse.eripgrep.Activator;
import org.eclipse.eripgrep.core.RipGrep;
import org.eclipse.jface.preference.*;
import org.eclipse.jface.util.PropertyChangeEvent;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.program.Program;
import org.eclipse.swt.widgets.*;
import org.eclipse.ui.*;
import org.eclipse.ui.preferences.ScopedPreferenceStore;

public class PreferencePage extends FieldEditorPreferencePage implements IWorkbenchPreferencePage {

  public static final String ID = "org.eclipse.eripgrep.PreferencePage";

  private ComboFieldEditor searchEngineEditor;
  private RipGrep.Kind searchEngine = RipGrep.Kind.AUTO;
  private FileFieldEditor ripGrepPathEditor;
  private Label versionLabel;

  public PreferencePage() {
    super(GRID);
  }

  @Override
  protected void createFieldEditors() {
    Composite parent = getFieldEditorParent();
    searchEngineEditor = new ComboFieldEditor(SEARCH_ENGINE, "&Engine: ",
        new String[][] { { "Auto (bgrep, then RipGrep)", RipGrep.Kind.AUTO.name() },
            { "RipGrep (rg)", RipGrep.Kind.RIPGREP.name() }, { "bgrep (Blood)", RipGrep.Kind.BGREP.name() } },
        parent);
    addField(searchEngineEditor);
    ripGrepPathEditor = new FileFieldEditor(RIPGREP_PATH, "&Path of the binary (overrides the engine above): ", parent);
    ripGrepPathEditor.getTextControl(parent).setMessage("Found automatically if empty");
    ripGrepPathEditor.getTextControl(parent).addModifyListener(e -> updateVersion());
    addField(ripGrepPathEditor);
    versionLabel = new Label(parent, SWT.NONE);
    versionLabel.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 3, 1));
    addField(new BooleanFieldEditor(SEARCH_IN_CLOSED_PROJECT, "Search in &closed project", parent));
    addField(new IntegerFieldEditor(THREAD_NUMBER, "&Number of threads (0: automatic) : ", parent, 3));
    addField(new IntegerFieldEditor(MAX_MATCHES, "&Maximum number of matches (0: no limit) : ", parent, 9));
    StringFieldEditor extraArgumentsEditor = new StringFieldEditor(EXTRA_ARGUMENTS, "&Additional arguments : ", parent);
    extraArgumentsEditor.getTextControl(parent).setMessage("e.g. --follow --max-filesize 1M");
    addField(extraArgumentsEditor);
    Link link = new Link(parent, SWT.NONE);
    link.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 3, 1));
    link.setText("<A href=\"https://github.com/BurntSushi/ripgrep\">Get RipGrep</A> \u00B7 "
        + "<A href=\"https://blood-lang.org/bgrep\">Get bgrep</A>");
    link.addSelectionListener(SelectionListener.widgetSelectedAdapter(e -> Program.launch(e.text)));
  }

  @Override
  protected void initialize() {
    super.initialize();
    searchEngine = RipGrep.Kind.from(getPreferenceStore().getString(SEARCH_ENGINE));
    updateVersion();
  }

  private void updateVersion() {
    if (versionLabel == null) {
      return;
    }
    String path = RipGrep.locate(ripGrepPathEditor.getStringValue(), searchEngine);
    String version = path != null ? RipGrep.version(path) : null;
    if (version == null) {
      versionLabel.setText("The search binary was not found.");
    } else {
      versionLabel.setText(version + " (" + path + ")");
    }
  }

  @Override
  public void propertyChange(PropertyChangeEvent event) {
    super.propertyChange(event);
    if (event.getSource() == searchEngineEditor && FieldEditor.VALUE.equals(event.getProperty())) {
      searchEngine = RipGrep.Kind.from(String.valueOf(event.getNewValue()));
      updateVersion();
    }
  }

  @Override
  public void init(IWorkbench workbench) {
    setPreferenceStore(new ScopedPreferenceStore(InstanceScope.INSTANCE, Activator.PLUGIN_ID));
  }

}
