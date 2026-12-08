import { createAsyncThunk, createSlice } from "@reduxjs/toolkit";
import { ordersApi } from "@/api";

const initialState = {
  orderList: [],
};

export const getAllOrdersForAdmin = createAsyncThunk("adminOrders/getAll", () =>
  ordersApi.adminGetOrders()
);

export const updateOrderStatus = createAsyncThunk(
  "adminOrders/updateStatus",
  ({ id, orderStatus }) => ordersApi.adminUpdateOrderStatus(id, orderStatus)
);

const adminOrderSlice = createSlice({
  name: "adminOrderSlice",
  initialState,
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(getAllOrdersForAdmin.pending, (state) => {
        state.isLoading = true;
      })
      .addCase(getAllOrdersForAdmin.fulfilled, (state, action) => {
        state.isLoading = false;
        state.orderList = action.payload.data;
      })
      .addCase(getAllOrdersForAdmin.rejected, (state) => {
        state.isLoading = false;
        state.orderList = [];
      });
  },
});

export default adminOrderSlice.reducer;
