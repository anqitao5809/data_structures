import jh61b.utils.Reflection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;

/** Performs some basic linked list tests. */
public class LinkedListDeque61BTest {

    @Test
    /** In this test, we have three different assert statements that verify that addFirst works correctly. */
    public void addFirstTestBasic() {
        Deque61B<String> lld1 = new LinkedListDeque61B<>();

        lld1.addFirst("back"); // after this call we expect: ["back"]
        assertThat(lld1.toList()).containsExactly("back").inOrder();

        lld1.addFirst("middle"); // after this call we expect: ["middle", "back"]
        assertThat(lld1.toList()).containsExactly("middle", "back").inOrder();

        lld1.addFirst("front"); // after this call we expect: ["front", "middle", "back"]
        assertThat(lld1.toList()).containsExactly("front", "middle", "back").inOrder();

         /* Note: The first two assertThat statements aren't really necessary. For example, it's hard
            to imagine a bug in your code that would lead to ["front"] and ["front", "middle"] failing,
            but not ["front", "middle", "back"].
          */
    }

    @Test
    /** In this test, we use only one assertThat statement. IMO this test is just as good as addFirstTestBasic.
     *  In other words, the tedious work of adding the extra assertThat statements isn't worth it. */
    public void addLastTestBasic() {
        Deque61B<String> lld1 = new LinkedListDeque61B<>();

        lld1.addLast("front"); // after this call we expect: ["front"]
        lld1.addLast("middle"); // after this call we expect: ["front", "middle"]
        lld1.addLast("back"); // after this call we expect: ["front", "middle", "back"]
        assertThat(lld1.toList()).containsExactly("front", "middle", "back").inOrder();
    }

    @Test
    /** This test performs interspersed addFirst and addLast calls. */
    public void addFirstAndAddLastTest() {
        Deque61B<Integer> lld1 = new LinkedListDeque61B<>();

         /* I've decided to add in comments the state after each call for the convenience of the
            person reading this test. Some programmers might consider this excessively verbose. */
        lld1.addLast(0);   // [0]
        lld1.addLast(1);   // [0, 1]
        lld1.addFirst(-1); // [-1, 0, 1]
        lld1.addLast(2);   // [-1, 0, 1, 2]
        lld1.addFirst(-2); // [-2, -1, 0, 1, 2]

        assertThat(lld1.toList()).containsExactly(-2, -1, 0, 1, 2).inOrder();
    }

    // Below, you'll write your own tests for LinkedListDeque61B.

    @Test
    /** This test verifies that isEmpty() outputs True when the list is empty **/
    public void testIsEmpty() {
        Deque61B<Integer> lld1 = new LinkedListDeque61B<>();

        assertThat(lld1.isEmpty()).isTrue();
        assertThat(lld1.toList()).isEmpty();

        lld1.addFirst(1);
        lld1.removeFirst();
        assertThat(lld1.isEmpty()).isTrue();

        lld1.addLast(1);
        lld1.removeLast();
        assertThat(lld1.isEmpty()).isTrue();

        lld1.addFirst(2);
        lld1.addLast(4);
        assertThat(lld1.toList()).containsExactly(2, 4).inOrder();

    }

    @Test
    /** This test verifies that isEmpty() outputs False when the list is not empty **/
    public void testIsNotEmpty() {
        Deque61B<Integer> lld1 = new LinkedListDeque61B<>();
        Deque61B<Integer> lld2 = new LinkedListDeque61B<>();

        lld1.addLast(0);   // [0]
        lld1.addLast(1);   // [0, 1]
        lld1.addFirst(-1); // [-1, 0, 1]
        lld1.addLast(2);   // [-1, 0, 1, 2]
        lld1.addFirst(-2);

        lld2.addFirst(0);

        assertThat(lld1.isEmpty()).isFalse();
        assertThat(lld2.isEmpty()).isFalse();


    }

    @Test
    /** This test outputs the size of a list is the number of elements it has excluding the sentinel (garbage placeholder cell) **/

    public void sizeTest() {
        Deque61B<Integer> lld1 = new LinkedListDeque61B<>();
        Deque61B<Integer> lld2 = new LinkedListDeque61B<>();

        assertThat(lld1.size()).isEqualTo(0);

        lld1.addFirst(1);
        lld1.addLast(2);

        assertThat(lld1.size()).isEqualTo(2);

        lld2.addLast(3456);
        lld2.addFirst(34);
        lld2.addLast(90);

        assertThat(lld2.size()).isEqualTo(3);
    }

    @Test
    /** These tests tests getFirst and getLast **/
    public void testGetFirstAndGetLast() {
        Deque61B<Integer> lld1 = new LinkedListDeque61B<>();

        assertThat(lld1.getFirst()).isEqualTo(null);
        assertThat(lld1.getLast()).isEqualTo(null);

        lld1.addFirst(1);

        assertThat(lld1.getLast()).isEqualTo(1);
        assertThat(lld1.getFirst()).isEqualTo(1);

        lld1.addFirst(2); //[2,1]
        lld1.addLast(3); //[2 , 1, 3]

        assertThat(lld1.getFirst()).isEqualTo(2);
        assertThat(lld1.getLast()).isEqualTo(3);

        Deque61B<Integer> lld2 = new LinkedListDeque61B<>();
        lld2.addLast(4);

        assertThat(lld2.getFirst()).isEqualTo(4);
        assertThat(lld2.getLast()).isEqualTo(4);
    }

    @Test
    /** test for get and getRecursive **/
    public void testGetAndGetRecursive() {
        Deque61B<Integer> lld1 = new LinkedListDeque61B<>();

        assertThat(lld1.get(3242)).isEqualTo(null);
        assertThat(lld1.get(0)).isEqualTo(null);
        assertThat(lld1.get(-1)).isEqualTo(null);

        assertThat(lld1.getRecursive(-2)).isEqualTo(null);

        lld1.addFirst(1);

        assertThat(lld1.get(0)).isEqualTo(1);
        assertThat(lld1.getRecursive(0)).isEqualTo(1);

        lld1.addFirst(2); //[2,1]
        lld1.addLast(3); //[2 , 1, 3]

        assertThat(lld1.get(2)).isEqualTo(3);
        assertThat(lld1.get(1)).isEqualTo(1);

        assertThat(lld1.getRecursive(3)).isEqualTo(null);
        assertThat(lld1.getRecursive(1)).isEqualTo(1);
    }

    @Test
    /** this test tests both removeFirst and removeLast **/
    public void testRemovalMethods() {
        Deque61B<Integer> lld1 = new LinkedListDeque61B<>();

        assertThat(lld1.removeLast()).isNull();
        assertThat(lld1.removeFirst()).isNull();

        assertThat(lld1.size()).isEqualTo(0);

        lld1.addLast(0);   // [0]
        lld1.addLast(1);   // [0, 1]
        lld1.addFirst(-1); // [-1, 0, 1]
        lld1.addLast(3); // [-1, 0, 1, 3]
        lld1.addLast(2);   // [-1, 0, 1, 3, 2]
        lld1.addFirst(-2); // [-2, -1, 0, 1, 3, 2]

        assertThat(lld1.removeFirst()).isEqualTo(-2);
        assertThat(lld1.toList()).containsExactly(-1, 0, 1, 3, 2).inOrder();

        assertThat(lld1.removeLast()).isEqualTo(2);
        assertThat(lld1.toList()).containsExactly(-1, 0, 1, 3).inOrder();

        int j = 4;
        while (j > 0) {
            lld1.removeLast();
            j -= 1;
        }

        assertThat(lld1.size()).isEqualTo(0);

        for (int i = 4; i > 0; i--) {
            lld1.addLast(2);
        }

        for (int i = 4; i > 0; i--) {
            lld1.removeFirst();
        }

        assertThat(lld1.removeLast()).isNull();
        assertThat(lld1.removeFirst()).isNull();

        assertThat(lld1.size()).isEqualTo(0);

    }
}