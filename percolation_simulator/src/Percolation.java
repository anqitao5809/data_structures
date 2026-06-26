import edu.princeton.cs.algs4.WeightedQuickUnionUF;

public class Percolation {
    private boolean[][] gridOpen;
    private WeightedQuickUnionUF u;
    private WeightedQuickUnionUF uFull;
    private int _N;
    private int openSitesNum;

    public Percolation(int N) {
        if (N <= 0) {
            throw new IllegalArgumentException();
        }
        _N = N;
        gridOpen = new boolean[N][N];
        u = new WeightedQuickUnionUF(N * N + 2); // N^2 is virtual top, N^2+1 is virtual bottom
        uFull = new WeightedQuickUnionUF(N * N + 1); // N^2 is the virtual top
        openSitesNum = 0;
    }

    public void open(int row, int col) {
        exception(row, col);
        if (!gridOpen[row][col]) {
            gridOpen[row][col] = true;
        } else {
            return;
        }
        int currentIdx = xyTo1D(row, col);
        if (row == 0) {
            u.union(currentIdx, _N * _N);
            uFull.union(currentIdx, _N * _N);
        }
        if (row == _N - 1) {
            u.union(currentIdx, _N * _N + 1);
        }
        if (row > 0 && isOpen(row - 1, col)) {
            u.union(currentIdx, xyTo1D(row - 1, col));
            uFull.union(currentIdx, xyTo1D(row - 1, col));
        }
        if (row < _N - 1 && isOpen(row + 1, col)) {
            u.union(currentIdx, xyTo1D(row + 1, col));
            uFull.union(currentIdx, xyTo1D(row + 1, col));
        }
        if (col > 0 && isOpen(row, col - 1)) {
            u.union(currentIdx, xyTo1D(row, col - 1));
            uFull.union(currentIdx, xyTo1D(row, col - 1));
        }
        if (col < _N - 1 && isOpen(row, col + 1)) {
            u.union(currentIdx, xyTo1D(row, col + 1));
            uFull.union(currentIdx, xyTo1D(row, col + 1));
        }
        openSitesNum++;
    }

    public boolean isOpen(int row, int col) {
        exception(row, col);
        return gridOpen[row][col];
    }

    public boolean isFull(int row, int col) {
        exception(row, col);
        return isOpen(row, col) && uFull.connected(xyTo1D(row, col), _N * _N);
    }

    public int numberOfOpenSites() {
        return openSitesNum;
    }

    public boolean percolates() {
        return u.connected(_N * _N, _N * _N + 1);
    }

    private void exception(int row, int col) {
        if (row < 0 || col < 0 || row >= _N || col >= _N) {
            throw new IndexOutOfBoundsException();
        }
    }

    private int xyTo1D(int row, int col) {
        return row * _N + col;
    }
}
