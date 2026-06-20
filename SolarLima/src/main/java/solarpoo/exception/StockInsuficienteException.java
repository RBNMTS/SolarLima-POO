package solarpoo.exception;

public class StockInsuficienteException extends Exception {

    private int stockDisponivel;

    public StockInsuficienteException(String msg, int stockDisponivel) {
        super(msg);
        this.stockDisponivel = stockDisponivel;
    }

    public int getStockDisponivel() {
        return stockDisponivel;
    }
}
