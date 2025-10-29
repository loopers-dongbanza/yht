
[https://school.programmers.co.kr/learn/courses/30/lessons/68935](https://school.programmers.co.kr/learn/courses/30/lessons/68935)

3진법 뒤집기

```jsx
class Solution {
    public int solution(int n) {
		StringBuilder str = new StringBuilder();

		while (n > 0) {
			str.append(n % 3);
			n /= 3;
		}

		return Integer.parseInt(str.toString(), 3);
    }
}
```

[https://school.programmers.co.kr/learn/courses/30/lessons/154538](https://school.programmers.co.kr/learn/courses/30/lessons/154538)

숫자 변환하기

```jsx
import java.util.LinkedList;
import java.util.Queue;

class Solution {
    public int solution(int x, int y, int n) {
        int result = -1;
		Queue<int[]> queue = new LinkedList<>();
		boolean[] visited = new boolean[1000001];

		queue.add(new int[] {x, 0});

		while (!queue.isEmpty()) {
			int[] poll = queue.poll();

			if (poll[0] == y) {
				result = poll[1];
				break;
			}

			if (poll[0] + n <= y && !visited[poll[0] + n]) {
				queue.add(new int[] {poll[0] + n, poll[1] + 1});
				visited[poll[0] + n] = true;
			}

			if (poll[0] * 2 <= y && !visited[poll[0] * 2]) {
				queue.add(new int[] {poll[0] * 2, poll[1] + 1});
				visited[poll[0] * 2] = true;
			}

			if (poll[0] * 3 <= y && !visited[poll[0] * 3]) {
				queue.add(new int[] {poll[0] * 3, poll[1] + 1});
				visited[poll[0] * 3] = true;
			}
		}
		return result;
    }
}
```

[https://school.programmers.co.kr/learn/courses/30/lessons/76502](https://school.programmers.co.kr/learn/courses/30/lessons/76502)

괄호 회전하기

```jsx
import java.util.Stack;

class Solution {
    public int solution(String s) {
        
		int result = 0;
		int n = s.length();
		Stack<Character> stack = new Stack<>();

		for (int x = 0; x < n; x++) {
			stack.clear();

			for (int y = 0; y < n; y++) {
				if (stack.isEmpty()) {
					stack.push(s.charAt(y));
				} else {
					if (stack.peek() == '(' && s.charAt(y) == ')') {
						stack.pop();
					} else if (stack.peek() == '[' && s.charAt(y) == ']') {
						stack.pop();
					} else if (stack.peek() == '{' && s.charAt(y) == '}') {
						stack.pop();
					} else {
						stack.push(s.charAt(y));
					}
				}
			}

			if (stack.isEmpty()) {
				result++;
			}

			s = s.substring(1, n) + s.charAt(0);
		}

		return result;
    }
}
```
