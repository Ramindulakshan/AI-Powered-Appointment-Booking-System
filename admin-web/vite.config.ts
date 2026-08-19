import react from '@vitejs/plugin-react';
export default {plugins:[react()],server:{port:5173},test:{environment:'jsdom',setupFiles:'./src/test/setup.ts'}};
