import { render, screen } from '@testing-library/react';

test('placeholder frontend test', () => {
  render(<div>SPA Heaven</div>);
  expect(screen.getByText('SPA Heaven')).toBeInTheDocument();
});
