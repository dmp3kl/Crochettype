export class HistoryManager<T> {
  private stack: T[];
  private cursor = 0;
  private readonly maxEntries: number;

  constructor(initial: T, maxEntries = 100) {
    this.stack = [initial];
    this.maxEntries = maxEntries;
  }

  get current(): T {
    return this.stack[this.cursor];
  }

  get canUndo(): boolean {
    return this.cursor > 0;
  }

  get canRedo(): boolean {
    return this.cursor < this.stack.length - 1;
  }

  push(next: T): void {
    if (next === this.current) return;
    if (this.cursor < this.stack.length - 1) {
      this.stack = this.stack.slice(0, this.cursor + 1);
    }
    this.stack.push(next);
    if (this.stack.length > this.maxEntries) {
      this.stack.shift();
    }
    this.cursor = this.stack.length - 1;
  }

  undo(): T | null {
    if (!this.canUndo) return null;
    this.cursor--;
    return this.current;
  }

  redo(): T | null {
    if (!this.canRedo) return null;
    this.cursor++;
    return this.current;
  }

  reset(state: T): void {
    this.stack = [state];
    this.cursor = 0;
  }
}
