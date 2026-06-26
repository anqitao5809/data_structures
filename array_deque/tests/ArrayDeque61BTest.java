import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Iterator;

import static com.google.common.truth.Truth.assertThat;

public class ArrayDeque61BTest {
    @Test
    public void testGetFirstandGetLast() {
        Deque61B<Integer> lst = new ArrayDeque61B<>();

        assertThat(lst.getFirst()).isNull();
        assertThat(lst.getLast()).isNull();

        lst.addFirst(3);
        lst.addLast(2);
        lst.addFirst(5);

        assertThat(lst.getFirst()).isEqualTo(5);
        assertThat(lst.getLast()).isEqualTo(2);
    }

    @Test
    public void testGet(){
        Deque61B<Integer> lst = new ArrayDeque61B<>();

        assertThat(lst.get(1)).isNull();
        assertThat(lst.get(0)).isNull();

        lst.addFirst(3);
        lst.addLast(2);
        lst.addFirst(5);
        lst.addLast(7);
        lst.addFirst(12);

        assertThat(lst.get(0)).isEqualTo(12);
        assertThat(lst.get(1)).isEqualTo(5);
        assertThat(lst.get(2)).isEqualTo(3);
        assertThat(lst.get(3)).isEqualTo(2);
        assertThat(lst.get(4)).isEqualTo(7);
        assertThat(lst.get(5)).isNull();
        assertThat(lst.get(-3)).isNull();
    }

    @Test
    public void testIsEmptyAndSize() {
        Deque61B<Integer> lst = new ArrayDeque61B<>();

        assertThat(lst.isEmpty()).isTrue();
        assertThat(lst.size()).isEqualTo(0);

        lst.addFirst(3);

        assertThat(lst.isEmpty()).isFalse();
        assertThat(lst.size()).isEqualTo(1);

        lst.addLast(2);
        lst.addFirst(5);
        lst.addLast(7);
        lst.addFirst(12);

        assertThat(lst.isEmpty()).isFalse();
        assertThat(lst.size()).isEqualTo(5);
    }

    @Test
    public void testToList() {
        Deque61B<Integer> lst = new ArrayDeque61B<>();

//        assertThat(lst.removeLast()).isNull();
//        assertThat(lst.removeFirst()).isNull();
        assertThat(lst.toList()).containsExactly();

        lst.addLast(0);   // [0]
        lst.addLast(1);   // [0, 1]
        lst.addFirst(-1); // [-1, 0, 1]
        lst.addLast(3); // [-1, 0, 1, 3]
        lst.addLast(2);   // [-1, 0, 1, 3, 2]
        lst.addFirst(-2); // [-2, -1, 0, 1, 3, 2]

        assertThat(lst.toList()).containsExactly(-2, -1, 0, 1, 3, 2).inOrder();

    }

    @Test
    public void testRemoveFirstAndLast() {
        Deque61B<Integer> lst = new ArrayDeque61B<>();

        assertThat(lst.removeLast()).isNull();
        assertThat(lst.removeFirst()).isNull();

        lst.addFirst(10);
        lst.removeFirst();
        lst.addFirst(20);
        lst.removeLast();
        assertThat(lst.getFirst()).isNull();
        assertThat(lst.getLast()).isNull();


        lst.addLast(0);   // [0]
        lst.addLast(1);   // [0, 1]
        lst.addFirst(-1); // [-1, 0, 1]
        lst.addLast(3); // [-1, 0, 1, 3]
        lst.addLast(2);   // [-1, 0, 1, 3, 2]
        lst.addFirst(-2); // [-2, -1, 0, 1, 3, 2]
        lst.removeFirst();
        lst.removeLast();
        lst.removeFirst();
        lst.removeLast();
        lst.addFirst(1);

        assertThat(lst.toList()).containsExactly(1, 0, 1).inOrder();
    }

    @Test
    public void testAddFirstAndLast() {
        Deque61B<Integer> lst = new ArrayDeque61B<>();

        for (int i = 0; i < 8; i++) {
            lst.addFirst(i);
        }
        lst.addFirst(8);
        assertThat(lst.toList()).containsExactly(8,7,6,5,4,3,2,1,0).inOrder();

        lst.removeLast();
        lst.removeFirst();

        assertThat(lst.toList()).containsExactly(7,6,5,4,3,2,1).inOrder();

        lst.addLast(0);

        assertThat(lst.size()).isEqualTo(8);

        for (int i =0; i < 20; i ++) {
            lst.addLast(5);
        }

        assertThat(lst.toList()).containsExactly(7,6,5,4,3,2,1,0,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5,5).inOrder();


    }

    @Test
    public void testRemoveFirstandLast() {
        Deque61B<Integer> lst = new ArrayDeque61B<>();
        Deque61B<Integer> lst1 = new ArrayDeque61B<>();

        for (int i = 0; i < 32; i++) {
            lst.addFirst(i);
        }

        //remove 25 elements from 32 elements, 7 elements left
        //need for resizing for arr size larger than 16
        for (int i = 0; i < 25; i++) {
            lst.removeFirst();
        }
        assertThat(lst.toList()).containsExactly(6,5,4,3,2,1,0).inOrder();

        //5 elements left, but arr size is 16, no need to resize yet
        for (int i = 0; i < 2; i++) {
            lst.removeFirst();
        }


        lst.removeFirst();
         //now need resizing because usage <=0.25
        assertThat(lst.toList()).containsExactly(3,2,1,0).inOrder();

        for (int i = 0; i < 4; i++) {
            lst.removeFirst();
        }



        for (int i = 0; i < 32; i++) {
            lst1.addFirst(i);
        }

        //remove 25 elements from 32 elements, 7 elements left
        //need for resizing for arr size larger than 16
        for (int i = 0; i < 25; i++) {
            lst1.removeLast();
        }
        assertThat(lst1.toList()).containsExactly(31,30,29,28,27,26,25).inOrder();

        //5 elements left, but arr size is 16, no need to resize yet
        for (int i = 0; i < 2; i++) {
            lst1.removeLast();
        }


        lst1.removeLast();
        //now need resizing because usage <=0.25
        assertThat(lst1.toList()).containsExactly(31,30,29,28).inOrder();

        for (int i = 0; i < 4; i++) {
            lst1.removeLast();
        }
        assertThat(lst1.size()).isEqualTo(0);
        lst1.removeLast();
        assertThat(lst1.size()).isEqualTo(0);

    }

    @Test
    public void testIterator() {
        Deque61B<Integer> lst = new ArrayDeque61B<>();

        lst.addLast(0);   // [0]
        lst.addLast(1);   // [0, 1]
        lst.addFirst(-1); // [-1, 0, 1]
        lst.addLast(3); // [-1, 0, 1, 3]
        lst.addLast(2);   // [-1, 0, 1, 3, 2]
        lst.addFirst(-2); // [-2, -1, 0, 1, 3, 2]
        lst.removeFirst();
        lst.removeLast();
        lst.removeFirst();
        lst.removeLast();
        lst.addFirst(1);  //[1,0,1]

        Iterator<Integer> seer = lst.iterator();

        while(seer.hasNext()) {
            System.out.println(seer.next());
        }
    }

    @Test
    public void testEquals() {
        Deque61B<Integer> lst = new ArrayDeque61B<>();
        Deque61B<Integer> lst1 = new ArrayDeque61B<>();

        assertThat(lst).isEqualTo(lst1);

        lst.addFirst(1);

        assertThat(lst.equals(lst1)).isFalse();

        lst1.addLast(1);

        assertThat(lst).isEqualTo(lst1);
    }

    @Test
    public void testToString() {
        Deque61B<String> lst = new ArrayDeque61B<>();

        assertThat(lst.toString()).isEqualTo("[]");

        lst.addLast("front");
        lst.addLast("middle");
        lst.addLast("back");

        assertThat(lst.toString()).isEqualTo("[front, middle, back]");
    }
}
