# 프로그래머스 문제 풀이 정리

## 1. 타겟 넘버
https://school.programmers.co.kr/learn/courses/30/lessons/43165

### 풀이 코드
```java
class Solution {
    
    public int solution(int[] numbers, int target) {
        
        int answer = 0;        
        answer = dfs(numbers, 0, 0, target);
        
        return answer;
    }
    
    public int dfs(int[] numbers, int n, int sum, int target) {
        
        if(n == numbers.length) {
            
            if(sum == target) {
                return 1;
            }
            return 0;
        }
        
        return dfs(numbers, n+1, sum+numbers[n], target) + dfs(numbers, n+1, sum-numbers[n], target);
    } 
    
    
}
```

## 2. 소수 찾기
https://school.programmers.co.kr/learn/courses/30/lessons/42839

### 풀이 코드
```java
import java.util.*;
class Solution {
    
    Set<Integer> numbersSet = new HashSet<>();
    
    public int solution(String numbers) {
    
        dfs("", numbers);

        int count = 0;
        Iterator<Integer> it = numbersSet.iterator();
        while (it.hasNext()) {
            int number = it.next();
            if (isPrime(number))
                count++;
        }
        
        return count;
    }
    
    public void dfs(String str, String numbers) {
        if (!str.equals(""))
            numbersSet.add(Integer.valueOf(str));

        for (int i = 0; i < numbers.length(); i++)
            dfs(str + numbers.charAt(i), numbers.substring(0, i) + numbers.substring(i + 1));
    }
    
    public boolean isPrime(int num) {
        if (num == 0 || num == 1)
            return false;
        int lim = (int)Math.sqrt(num);

        for (int i = 2; i <= lim; i++)
            if (num % i == 0)
                return false;

        return true;
    }
}
```

## 3. 카펫
https://school.programmers.co.kr/learn/courses/30/lessons/42842

### 풀이 코드
```java
class Solution {
    public int[] solution(int brown, int yellow) {
        int[] answer = new int[2];
        int mul = brown + yellow;
        int add = (brown + 4) / 2;
        
        for(int i=1; i<=mul; i++) {
            int j=mul/i;
            if(i*j==mul) {
                if(i+j==add) {
                    answer[0] = j;
                    answer[1] = i;
                    break;
                }
            }
        }
        return answer;
    }
}
```