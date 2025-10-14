package 완전탐색;

import java.util.ArrayList;

public class 모의고사 {

	public int[] solution(int[] answers) {

		int[] s1 = {1, 2, 3, 4, 5};
		int[] s2 = {2, 1, 2, 3, 2, 4, 2, 5};
		int[] s3 = {3, 3, 1, 1, 2, 2, 4, 4, 5, 5};

		int[] ans = new int[3];
		for (int i = 0; i < answers.length; i++) {
			if (answers[i] == s1[i % 5]) {
				ans[0]++;
			}

			if (answers[i] == s2[i % 8]) {
				ans[1]++;
			}
			if (answers[i] == s3[i % 10]) {
				ans[2]++;
			}
		}

		int max = Math.max(ans[0], Math.max(ans[1], ans[2]));

		ArrayList<Integer> result = new ArrayList<>();

		for (int i = 0; i < 3; i++) {
			if (ans[i] == max)
				result.add(i + 1);
		}

		return result.stream().mapToInt(i -> i).toArray();
	}
}
