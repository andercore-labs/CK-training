export interface ContactFormData {
  email: string;
  fullName: string;
  message: string;
}

export type ValidationErrors = Partial<Record<keyof ContactFormData, string>>;
