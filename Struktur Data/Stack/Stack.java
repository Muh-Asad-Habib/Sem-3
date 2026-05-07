package Stack;

public class Stack {
    char stack[] = new char[20];
    int top;

    public void push(char data)
    {
        stack[top] = data;
        top++;
    }

    public int pop()
    {
        char data;
        top--;
        data = stack[top];
        return data;
    }

    public void tampil ()
    {
        for (int i = top-1; i >=0; i--)

        {
            System.out.print(stack [i] + " ");
        }
    }
}
