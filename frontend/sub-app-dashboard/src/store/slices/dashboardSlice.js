import { createSlice } from '@reduxjs/toolkit';

const initialState = {
  stats: {
    totalUsers: 0,
    totalRoles: 0,
    totalPermissions: 0,
    totalProjects: 0
  },
  loading: false
};

const dashboardSlice = createSlice({
  name: 'dashboard',
  initialState,
  reducers: {
    setStats: (state, action) => {
      state.stats = action.payload;
    },
    setLoading: (state, action) => {
      state.loading = action.payload;
    }
  }
});

export const { setStats, setLoading } = dashboardSlice.actions;
export default dashboardSlice.reducer;
