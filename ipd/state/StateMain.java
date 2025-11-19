//main
package ipd.state;

import ipd.state.gui.ServerPanel;
public class StateMain {

    public static void main(String[] args) throws InterruptedException {
        ServerPanel.showGui();
        /* 
         ------------------------------
         Instrucciones de compilación y ejecución:
         ------------------------------
         1) asegúrate de tener la jerarquía de paquetes:
            src/ipd/state/*.java
            src/ipd/state/states/*.java
            src/ipd/state/gui/*.java
         2) compilar:
        
         3) ejecutar GUI:
            java -cp out ipd.state.gui.ServerGuiMain
        
         Notas:
         - El GUI usa un Swing Timer para refrescar el estado del servidor cada 500ms.
         - ConsoleAppender redirige System.out y System.err al JTextArea de logs de forma segura
          (usando SwingUtilities.invokeLater para las actualizaciones de UI desde hilos).
         -
        */
    }
}