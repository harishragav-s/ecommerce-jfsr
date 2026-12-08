import { createAsyncThunk, createSlice } from "@reduxjs/toolkit";
import { ordersApi } from "@/api";

const initialState = {
  approvalURL: null,
  isLoading: false,
  orderId: null,
  orderList: [],
};

export const createNewOrder = createAsyncThunk("orders/create", (orderData) =>
  ordersApi.createOrder(orderData)
);

export const capturePayment = createAsyncThunk("orders/capture", (data) =>
  ordersApi.capturePayment(data)
);

export const getAllOrdersByUserId = createAsyncThunk("orders/getAll", (userId) =>
  ordersApi.getOrders(userId)
);

const shoppingOrderSlice = createSlice({
  name: "shoppingOrderSlice",
  initialState,
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(createNewOrder.pending, (state) => {
        state.isLoading = true;
      })
      .addCase(createNewOrder.fulfilled, (state, action) => {
        state.isLoading = false;
        state.approvalURL = action.payload.approvalURL;
        state.orderId = action.payload.orderId;
        sessionStorage.setItem(
          "currentOrderId",
          JSON.stringify(action.payload.orderId)
        );
      })
      .addCase(createNewOrder.rejected, (state) => {
        state.isLoading = false;
        state.approvalURL = null;
        state.orderId = null;
      })
      .addCase(getAllOrdersByUserId.pending, (state) => {
        state.isLoading = true;
      })
      .addCase(getAllOrdersByUserId.fulfilled, (state, action) => {
        state.isLoading = false;
        state.orderList = action.payload.data;
      })
      .addCase(getAllOrdersByUserId.rejected, (state) => {
        state.isLoading = false;
        state.orderList = [];
      });
  },
});

export default shoppingOrderSlice.reducer;
