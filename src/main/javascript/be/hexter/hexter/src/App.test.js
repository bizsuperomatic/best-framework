import { render, screen } from "@testing-library/react";
import App from "./App";

test("renders the login form", () => {
  render(<App />);
  expect(screen.getByLabelText(/email address/i)).toBeInTheDocument();
  expect(screen.getByRole("button", { name: /login/i })).toBeInTheDocument();
});
