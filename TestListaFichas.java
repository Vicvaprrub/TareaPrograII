import cr.ac.una.tareaprograii.model.ListaFichas;

public class TestListaFichas {
    public static void main(String[] args) {
        ListaFichas lista = ListaFichas.cargarFichas();
        System.out.println("ListaFichas cargada: " + (lista != null ? "OK" : "NULL"));
        if(lista != null) {
            System.out.println("Fichas en la lista: " + lista.ListaFichas.size());
            for(int i = 0; i < Math.min(3, lista.ListaFichas.size()); i++) {
                var ficha = lista.ListaFichas.get(i);
                System.out.println("  Ficha " + i + ": Cliente=" + ficha.getCliente().getNombre() + 
                                   ", Tramite=" + ficha.getTramite().getNombre() + 
                                   ", Estado=" + ficha.getEstado());
            }
        }
    }
}
